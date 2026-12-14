package com.genapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.genapp.config.DataSeeder;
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

/**
 * 50 Functional Test Cases derived from docs/TECHNICAL_ANALYSIS_v1.0.0.md
 * (documented in docs/FUNCTIONAL_TEST_CASES.md).
 */
@SpringBootTest
@AutoConfigureMockMvc
class Functional50Test {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CustomerSecureRepository customerSecureRepository;

    private String validCustomerJson(String first, String last, String postcode) {
        return """
                {"firstName":"%s","lastName":"%s","dateOfBirth":"1988-06-15",
                 "houseName":"Rose Villa","houseNumber":"10","postcode":"%s",
                 "phoneHome":"01962 111222","phoneMobile":"07700 111222","emailAddress":"test@genapp.io"}
                """.formatted(first, last, postcode);
    }

    private String validMotorJson(int custNum, String lastChanged) {
        String lc = lastChanged == null ? "" : "\"lastChanged\":\"" + lastChanged + "\",";
        return """
                {"customerNumber":%d,"issueDate":"2026-01-01","expiryDate":"2027-01-01",%s
                 "make":"VOLVO","model":"XC40","value":30000,"regNumber":"ab26xyz",
                 "colour":"SILVER","cc":2000,"yearOfManufacture":"2024-05-01","premium":800,"accidents":0}
                """.formatted(custNum, lc);
    }

    private String validEndowmentJson(int custNum, String lastChanged, String wp) {
        String lc = lastChanged == null ? "" : "\"lastChanged\":\"" + lastChanged + "\",";
        return """
                {"customerNumber":%d,"issueDate":"2026-01-01","expiryDate":"2041-01-01",%s
                 "withProfits":"%s","equities":"n","managedFund":"y",
                 "fundName":"GROWTH1","term":15,"sumAssured":150000,"lifeAssured":"John Tester"}
                """.formatted(custNum, lc, wp);
    }

    private String validHouseJson(int custNum, String lastChanged, String postcode) {
        String lc = lastChanged == null ? "" : "\"lastChanged\":\"" + lastChanged + "\",";
        return """
                {"customerNumber":%d,"issueDate":"2026-01-01","expiryDate":"2027-01-01",%s
                 "propertyType":"SEMI","bedrooms":3,"value":350000,
                 "houseName":"OAK HOUSE","houseNumber":"7","postcode":"%s"}
                """.formatted(custNum, lc, postcode);
    }

    private String validCommercialJson(int custNum, String zip) {
        return """
                {"customerNumber":%d,"issueDate":"2026-01-01","expiryDate":"2027-01-01",
                 "address":"50 MARKET ST","zipcode":"%s","latitudeN":"51.1","longitudeW":"1.3",
                 "customer":"BETA CORP","propertyType":"RETAIL",
                 "firePeril":2,"firePremium":400,"crimePeril":1,"crimePremium":200,
                 "floodPeril":1,"floodPremium":150,"weatherPeril":1,"weatherPremium":100,
                 "status":1,"rejectionReason":"ACTIVE"}
                """.formatted(custNum, zip);
    }

    @Test void ft01_healthReturnsUp() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.returnCode").value("00"));
    }

    @Test void ft02_inquireCustomer1() throws Exception {
        mockMvc.perform(get("/api/v1/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andExpect(jsonPath("$.data.firstName").value("Andrew"));
    }

    @Test void ft03_inquireCustomer10() throws Exception {
        mockMvc.perform(get("/api/v1/customers/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andExpect(jsonPath("$.data.lastName").value("Stranks"));
    }

    @Test void ft04_inquireMissingCustomerRc01() throws Exception {
        mockMvc.perform(get("/api/v1/customers/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.returnCode").value("01"));
    }

    @Test void ft05_inquireNonNumericCustomerRc98() throws Exception {
        mockMvc.perform(get("/api/v1/customers/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnCode").value("98"));
    }

    @Test void ft06_addCustomerIdAtLeast1000001() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson("Clara", "Oswald", "SW1A1AA")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andReturn();
        int id = objectMapper.readTree(r.getResponse().getContentAsString()).path("data").path("customerNumber").asInt();
        assertThat(id).isGreaterThanOrEqualTo(1_000_001);
    }

    @Test void ft07_addCustomerUppercasesPostcode() throws Exception {
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson("Amy", "Pond", "eh11aa")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.postcode").value("EH11AA"));
    }

    @Test void ft08_addCustomerCreatesSecureRow() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson("Rory", "Williams", "CF101AA")))
                .andExpect(status().isCreated())
                .andReturn();
        int id = objectMapper.readTree(r.getResponse().getContentAsString()).path("data").path("customerNumber").asInt();
        var sec = customerSecureRepository.findById(id);
        assertThat(sec).isPresent();
        assertThat(sec.get().getCustomerPass()).isEqualTo(DataSeeder.DEFAULT_PASS_HASH);
    }

    @Test void ft09_customerFirstNameTooLongRc98() throws Exception {
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson("ABCDEFGHIJK", "Short", "SO212JN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnCode").value("98"));
    }

    @Test void ft10_customerLastNameTooLongRc98() throws Exception {
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson("Bob", "A".repeat(21), "SO212JN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnCode").value("98"));
    }

    @Test void ft11_customerMissingDobRc98() throws Exception {
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Bob\",\"lastName\":\"Smith\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnCode").value("98"));
    }

    @Test void ft12_customerPostcodeTooLongRc98() throws Exception {
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson("Bob", "Smith", "123456789")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnCode").value("98"));
    }

    @Test void ft13_updateCustomerUppercasesPostcode() throws Exception {
        MvcResult c = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson("Donna", "Noble", "W1A1AA")))
                .andReturn();
        int id = objectMapper.readTree(c.getResponse().getContentAsString()).path("data").path("customerNumber").asInt();
        mockMvc.perform(put("/api/v1/customers/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson("Donna", "Temple", "e11aa")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andExpect(jsonPath("$.data.lastName").value("Temple"))
                .andExpect(jsonPath("$.data.postcode").value("E11AA"));
    }

    @Test void ft14_updateMissingCustomerRc01() throws Exception {
        mockMvc.perform(put("/api/v1/customers/888888")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCustomerJson("Ghost", "User", "AA11AA")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.returnCode").value("01"));
    }

    @Test void ft15_customerNumPoliciesCount() throws Exception {
        mockMvc.perform(get("/api/v1/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.numPolicies").isNumber());
    }

    @Test void ft16_inquireSeededMotor1() throws Exception {
        mockMvc.perform(get("/api/v1/policies/motor/2/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.make").value("FORD"))
                .andExpect(jsonPath("$.data.model").value("KA"));
    }

    @Test void ft17_inquireSeededMotor3() throws Exception {
        mockMvc.perform(get("/api/v1/policies/motor/5/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"));
    }

    @Test void ft18_inquireMotorWrongCustomerRc01() throws Exception {
        mockMvc.perform(get("/api/v1/policies/motor/9/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.returnCode").value("01"));
    }

    @Test void ft19_addMotorAssignsIdAndUppercasesReg() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/policies/motor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validMotorJson(2, null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andExpect(jsonPath("$.data.regNumber").value("AB26XYZ"))
                .andReturn();
        int pid = objectMapper.readTree(r.getResponse().getContentAsString()).path("data").path("policyNumber").asInt();
        assertThat(pid).isGreaterThanOrEqualTo(1_000_001);
        mockMvc.perform(delete("/api/v1/policies/motor/2/" + pid));
    }

    @Test void ft20_addMotorMissingCustomerRc70() throws Exception {
        mockMvc.perform(post("/api/v1/policies/motor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validMotorJson(999999, null)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.returnCode").value("70"));
    }

    @Test void ft21_addMotorRegTooLongRc98() throws Exception {
        String bad = validMotorJson(2, null).replace("ab26xyz", "12345678");
        mockMvc.perform(post("/api/v1/policies/motor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnCode").value("98"));
    }

    @Test void ft22_addMotorMakeTooLongRc98() throws Exception {
        String bad = validMotorJson(2, null).replace("VOLVO", "A".repeat(16));
        mockMvc.perform(post("/api/v1/policies/motor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnCode").value("98"));
    }

    @Test void ft23_updateMotorFreshTimestampRotates() throws Exception {
        MvcResult c = mockMvc.perform(post("/api/v1/policies/motor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validMotorJson(2, null)))
                .andReturn();
        JsonNode d = objectMapper.readTree(c.getResponse().getContentAsString()).path("data");
        int pid = d.path("policyNumber").asInt();
        String ts1 = d.path("lastChanged").asText();

        MvcResult u = mockMvc.perform(put("/api/v1/policies/motor/2/" + pid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validMotorJson(2, ts1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"))
                .andReturn();
        String ts2 = objectMapper.readTree(u.getResponse().getContentAsString()).path("data").path("lastChanged").asText();
        assertThat(ts2).isNotEqualTo(ts1);
        mockMvc.perform(delete("/api/v1/policies/motor/2/" + pid));
    }

    @Test void ft24_updateMotorStaleTimestampRc02() throws Exception {
        mockMvc.perform(put("/api/v1/policies/motor/2/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validMotorJson(2, "1999-01-01 00:00:00.000000")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.returnCode").value("02"));
    }

    @Test void ft25_updateMotorMissingTimestampRc02() throws Exception {
        mockMvc.perform(put("/api/v1/policies/motor/2/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validMotorJson(2, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.returnCode").value("02"));
    }

    @Test void ft26_deleteMotorThenNotFound() throws Exception {
        MvcResult c = mockMvc.perform(post("/api/v1/policies/motor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validMotorJson(2, null)))
                .andReturn();
        int pid = objectMapper.readTree(c.getResponse().getContentAsString()).path("data").path("policyNumber").asInt();
        mockMvc.perform(delete("/api/v1/policies/motor/2/" + pid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"));
        mockMvc.perform(get("/api/v1/policies/motor/2/" + pid))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.returnCode").value("01"));
    }

    @Test void ft27_deleteMissingMotorRc01() throws Exception {
        mockMvc.perform(delete("/api/v1/policies/motor/2/888888"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.returnCode").value("01"));
    }

    @Test void ft28_inquireSeededEndowment4() throws Exception {
        mockMvc.perform(get("/api/v1/policies/endowment/8/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fundName").value("LIONTMR"));
    }

    @Test void ft29_inquireSeededEndowment5() throws Exception {
        mockMvc.perform(get("/api/v1/policies/endowment/3/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"));
    }

    @Test void ft30_crossTypeEndowmentLookupRc01() throws Exception {
        mockMvc.perform(get("/api/v1/policies/endowment/2/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.returnCode").value("01"));
    }

    @Test void ft31_addEndowmentNormalizesFlags() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/policies/endowment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validEndowmentJson(8, null, "y")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.withProfits").value("Y"))
                .andExpect(jsonPath("$.data.equities").value("N"))
                .andExpect(jsonPath("$.data.managedFund").value("Y"))
                .andReturn();
        int pid = objectMapper.readTree(r.getResponse().getContentAsString()).path("data").path("policyNumber").asInt();
        mockMvc.perform(delete("/api/v1/policies/endowment/8/" + pid));
    }

    @Test void ft32_addEndowmentMissingCustomerRc70() throws Exception {
        mockMvc.perform(post("/api/v1/policies/endowment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validEndowmentJson(999999, null, "Y")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.returnCode").value("70"));
    }

    @Test void ft33_addEndowmentInvalidFlagRc98() throws Exception {
        mockMvc.perform(post("/api/v1/policies/endowment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validEndowmentJson(8, null, "X")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnCode").value("98"));
    }

    @Test void ft34_updateEndowmentFreshTimestamp() throws Exception {
        MvcResult c = mockMvc.perform(post("/api/v1/policies/endowment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validEndowmentJson(8, null, "Y")))
                .andReturn();
        JsonNode d = objectMapper.readTree(c.getResponse().getContentAsString()).path("data");
        int pid = d.path("policyNumber").asInt();
        String ts = d.path("lastChanged").asText();
        mockMvc.perform(put("/api/v1/policies/endowment/8/" + pid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validEndowmentJson(8, ts, "N")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.withProfits").value("N"));
        mockMvc.perform(delete("/api/v1/policies/endowment/8/" + pid));
    }

    @Test void ft35_updateEndowmentStaleTimestampRc02() throws Exception {
        mockMvc.perform(put("/api/v1/policies/endowment/8/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validEndowmentJson(8, "1999-01-01 00:00:00.000000", "Y")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.returnCode").value("02"));
    }

    @Test void ft36_deleteEndowmentThenNotFound() throws Exception {
        MvcResult c = mockMvc.perform(post("/api/v1/policies/endowment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validEndowmentJson(8, null, "Y")))
                .andReturn();
        int pid = objectMapper.readTree(c.getResponse().getContentAsString()).path("data").path("policyNumber").asInt();
        mockMvc.perform(delete("/api/v1/policies/endowment/8/" + pid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"));
        mockMvc.perform(get("/api/v1/policies/endowment/8/" + pid))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.returnCode").value("01"));
    }

    @Test void ft37_inquireSeededHouse6() throws Exception {
        mockMvc.perform(get("/api/v1/policies/house/4/6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"));
    }

    @Test void ft38_inquireSeededHouse7FixedQuirk() throws Exception {
        mockMvc.perform(get("/api/v1/policies/house/6/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.houseName").value("HOME FARM"));
    }

    @Test void ft39_addHouseUppercasesPostcode() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/policies/house")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validHouseJson(5, null, "ox11aa")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.postcode").value("OX11AA"))
                .andReturn();
        int pid = objectMapper.readTree(r.getResponse().getContentAsString()).path("data").path("policyNumber").asInt();
        assertThat(pid).isGreaterThanOrEqualTo(1_000_001);
        mockMvc.perform(delete("/api/v1/policies/house/5/" + pid));
    }

    @Test void ft40_addHouseMissingCustomerRc70() throws Exception {
        mockMvc.perform(post("/api/v1/policies/house")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validHouseJson(999999, null, "OX11AA")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.returnCode").value("70"));
    }

    @Test void ft41_updateHouseFreshTimestamp() throws Exception {
        MvcResult c = mockMvc.perform(post("/api/v1/policies/house")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validHouseJson(5, null, "OX11AA")))
                .andReturn();
        JsonNode d = objectMapper.readTree(c.getResponse().getContentAsString()).path("data");
        int pid = d.path("policyNumber").asInt();
        String ts = d.path("lastChanged").asText();
        mockMvc.perform(put("/api/v1/policies/house/5/" + pid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validHouseJson(5, ts, "cb11aa")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.postcode").value("CB11AA"));
        mockMvc.perform(delete("/api/v1/policies/house/5/" + pid));
    }

    @Test void ft42_updateHouseStaleTimestampRc02() throws Exception {
        mockMvc.perform(put("/api/v1/policies/house/4/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validHouseJson(4, "1999-01-01 00:00:00.000000", "SO212JN")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.returnCode").value("02"));
    }

    @Test void ft43_deleteHouseThenNotFound() throws Exception {
        MvcResult c = mockMvc.perform(post("/api/v1/policies/house")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validHouseJson(5, null, "OX11AA")))
                .andReturn();
        int pid = objectMapper.readTree(c.getResponse().getContentAsString()).path("data").path("policyNumber").asInt();
        mockMvc.perform(delete("/api/v1/policies/house/5/" + pid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"));
        mockMvc.perform(get("/api/v1/policies/house/5/" + pid))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.returnCode").value("01"));
    }

    @Test void ft44_commercialExact01ICOM() throws Exception {
        mockMvc.perform(get("/api/v1/policies/commercial/5/9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.address").value("TURF MOOR"));
    }

    @Test void ft45_commercialByPolicy02ICOM() throws Exception {
        mockMvc.perform(get("/api/v1/policies/commercial").param("policyNumber", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].customer").value("IBM"));
    }

    @Test void ft46_commercialByCustomer03ICOM() throws Exception {
        mockMvc.perform(get("/api/v1/policies/commercial").param("customerNumber", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].policyNumber").value(10));
    }

    @Test void ft47_commercialByPostcode05ICOMCaseInsensitive() throws Exception {
        mockMvc.perform(get("/api/v1/policies/commercial").param("postcode", "bb104bx"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].propertyType").value("STADIUM"));
    }

    @Test void ft48_commercialSearchNoParamsRc98() throws Exception {
        mockMvc.perform(get("/api/v1/policies/commercial"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.returnCode").value("98"));
    }

    @Test void ft49_commercialAddAndDelete() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/policies/commercial")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCommercialJson(1, "ec1a1bb")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.zipcode").value("EC1A1BB"))
                .andReturn();
        int pid = objectMapper.readTree(r.getResponse().getContentAsString()).path("data").path("policyNumber").asInt();
        mockMvc.perform(delete("/api/v1/policies/commercial/1/" + pid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnCode").value("00"));
    }

    @Test void ft50_commercialUpdateUnsupportedRc99() throws Exception {
        mockMvc.perform(put("/api/v1/policies/commercial/5/9")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.returnCode").value("99"));
    }
}
