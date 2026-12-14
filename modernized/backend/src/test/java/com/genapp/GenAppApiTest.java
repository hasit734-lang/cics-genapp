package com.genapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.genapp.repository.CustomerSecureRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GenAppApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerSecureRepository customerSecureRepository;

    @Test
    void healthEndpointReturnsUp() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("genapp-backend"))
                .andExpect(jsonPath("$.returnCode").value("00"));
    }

    @Test
    void customerInquireSeededAndNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andExpect(jsonPath("$.data.firstName").value("Andrew"))
                .andExpect(jsonPath("$.data.lastName").value("Pandy"))
                .andExpect(jsonPath("$.data.postcode").value("PI101OO"));

        mockMvc.perform(get("/api/v1/customers/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.returnCode").value("01"));
    }

    @Test
    void customerAddUppercasesPostcodeCreatesSecureRowAndStartsAt1000001() throws Exception {
        String body = """
                {
                  "firstName": "Alice",
                  "lastName": "Tester",
                  "dateOfBirth": "1990-05-15",
                  "houseName": "Oak Cottage",
                  "houseNumber": "12",
                  "postcode": "so212jn",
                  "phoneHome": "01962 555000",
                  "phoneMobile": "07700 900123",
                  "emailAddress": "alice@example.com"
                }
                """;
        MvcResult res = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andExpect(jsonPath("$.data.postcode").value("SO212JN"))
                .andReturn();

        JsonNode json = objectMapper.readTree(res.getResponse().getContentAsString());
        int id = json.path("data").path("customerNumber").asInt();
        assertThat(id).isGreaterThanOrEqualTo(1_000_001);
        assertThat(customerSecureRepository.findById(id)).isPresent();
    }

    @Test
    void customerValidationReturnsRc98() throws Exception {
        String tooLong = """
                {
                  "firstName": "VeryLongFirstNameExceeding10",
                  "lastName": "Smith",
                  "dateOfBirth": "1985-01-01"
                }
                """;
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tooLong))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnCode").value("98"));
    }

    @Test
    void motorPolicyCrudAndOptimisticConcurrencyRc02() throws Exception {
        // Seeded inquire
        mockMvc.perform(get("/api/v1/policies/motor/2/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andExpect(jsonPath("$.data.make").value("FORD"))
                .andExpect(jsonPath("$.data.regNumber").value("LL60LOO"));

        // Add for non-existent customer -> RC 70
        String badFk = """
                {
                  "customerNumber": 999999,
                  "issueDate": "2026-01-01",
                  "expiryDate": "2027-01-01",
                  "make": "BMW",
                  "model": "320I",
                  "value": 25000,
                  "regNumber": "AB26CDE",
                  "colour": "BLUE",
                  "cc": 2000,
                  "yearOfManufacture": "2024-03-01",
                  "premium": 900,
                  "accidents": 0
                }
                """;
        mockMvc.perform(post("/api/v1/policies/motor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badFk))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.returnCode").value("70"));

        // Add for valid customer 2
        String addBody = badFk.replace("999999", "2");
        MvcResult created = mockMvc.perform(post("/api/v1/policies/motor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(addBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andReturn();
        JsonNode createdNode = objectMapper.readTree(created.getResponse().getContentAsString()).path("data");
        int policyNum = createdNode.path("policyNumber").asInt();
        String ts1 = createdNode.path("lastChanged").asText();
        assertThat(policyNum).isGreaterThanOrEqualTo(1_000_001);

        // Stale timestamp update -> RC 02
        String staleUpdate = """
                {
                  "customerNumber": 2,
                  "issueDate": "2026-01-01",
                  "expiryDate": "2027-01-01",
                  "lastChanged": "1999-01-01 00:00:00.000000",
                  "make": "BMW",
                  "model": "330I",
                  "value": 27000,
                  "regNumber": "AB26CDE",
                  "colour": "BLACK",
                  "cc": 2000,
                  "yearOfManufacture": "2024-03-01",
                  "premium": 950,
                  "accidents": 0
                }
                """;
        mockMvc.perform(put("/api/v1/policies/motor/2/" + policyNum)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(staleUpdate))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.returnCode").value("02"));

        // Fresh timestamp update -> RC 00
        String goodUpdate = staleUpdate.replace("1999-01-01 00:00:00.000000", ts1);
        mockMvc.perform(put("/api/v1/policies/motor/2/" + policyNum)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(goodUpdate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andExpect(jsonPath("$.data.colour").value("BLACK"));

        // Delete -> RC 00 then RC 01
        mockMvc.perform(delete("/api/v1/policies/motor/2/" + policyNum))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"));
        mockMvc.perform(get("/api/v1/policies/motor/2/" + policyNum))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.returnCode").value("01"));
    }

    @Test
    void endowmentHouseAndCommercialSearchModesWork() throws Exception {
        // Seeded endowment
        mockMvc.perform(get("/api/v1/policies/endowment/8/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fundName").value("LIONTMR"));

        // Seeded house policy 7 (fixed quirk)
        mockMvc.perform(get("/api/v1/policies/house/6/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.propertyType").value("FARM"))
                .andExpect(jsonPath("$.data.houseName").value("HOME FARM"));

        // Commercial 02ICOM (by policy), 03ICOM (by customer), 05ICOM (by postcode)
        mockMvc.perform(get("/api/v1/policies/commercial").param("policyNumber", "9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].address").value("TURF MOOR"));
        mockMvc.perform(get("/api/v1/policies/commercial").param("customerNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].customer").value("IBM"));
        mockMvc.perform(get("/api/v1/policies/commercial").param("postcode", "bb104bx"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].propertyType").value("STADIUM"));

        // Commercial update unsupported -> 405 / RC 99
        mockMvc.perform(put("/api/v1/policies/commercial/5/9")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.returnCode").value("99"));
    }
}
