package com.genapp.service;

import com.genapp.common.GenAppException;
import com.genapp.dto.*;
import com.genapp.entity.*;
import com.genapp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class PolicyService {
    private static final int MIN_GENERATED_ID = 1_000_001;
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");

    private final CustomerRepository customerRepo;
    private final PolicyRepository policyRepo;
    private final MotorRepository motorRepo;
    private final EndowmentRepository endowmentRepo;
    private final HouseRepository houseRepo;
    private final CommercialRepository commercialRepo;
    private final ClaimRepository claimRepo;

    public PolicyService(
            CustomerRepository customerRepo,
            PolicyRepository policyRepo,
            MotorRepository motorRepo,
            EndowmentRepository endowmentRepo,
            HouseRepository houseRepo,
            CommercialRepository commercialRepo,
            ClaimRepository claimRepo) {
        this.customerRepo = customerRepo;
        this.policyRepo = policyRepo;
        this.motorRepo = motorRepo;
        this.endowmentRepo = endowmentRepo;
        this.houseRepo = houseRepo;
        this.commercialRepo = commercialRepo;
        this.claimRepo = claimRepo;
    }

    // ==================== MOTOR (SSP1) ====================

    @Transactional(readOnly = true)
    public MotorPolicyDto inquireMotor(Integer customerNumber, Integer policyNumber) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "M", "Motor");
        MotorEntity m = motorRepo.findById(policyNumber)
                .orElseThrow(() -> GenAppException.notFound("Motor policy " + policyNumber + " not found"));
        return toMotorDto(p, m);
    }

    @Transactional
    public synchronized MotorPolicyDto addMotor(MotorPolicyDto dto) {
        requireCustomer(dto.customerNumber());
        int nextId = nextPolicyNumber();
        PolicyEntity p = createBasePolicy(nextId, dto.customerNumber(), dto.issueDate(), dto.expiryDate(),
                "M", dto.brokerId(), dto.brokersReference(), dto.payment());
        MotorEntity m = new MotorEntity();
        m.setPolicyNumber(nextId);
        applyMotorFields(m, dto);
        motorRepo.save(m);
        return toMotorDto(p, m);
    }

    @Transactional
    public MotorPolicyDto updateMotor(Integer customerNumber, Integer policyNumber, MotorPolicyDto dto) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "M", "Motor");
        verifyLastChanged(p, dto.lastChanged());
        MotorEntity m = motorRepo.findById(policyNumber)
                .orElseThrow(() -> GenAppException.notFound("Motor policy " + policyNumber + " not found"));
        applyMotorFields(m, dto);
        motorRepo.save(m);
        updateBasePolicy(p, dto.issueDate(), dto.expiryDate(), dto.brokerId(), dto.brokersReference(), dto.payment());
        return toMotorDto(p, m);
    }

    @Transactional
    public void deleteMotor(Integer customerNumber, Integer policyNumber) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "M", "Motor");
        claimRepo.deleteByPolicyNumber(policyNumber);
        motorRepo.deleteById(policyNumber);
        policyRepo.delete(p);
    }

    // ==================== ENDOWMENT (SSP2) ====================

    @Transactional(readOnly = true)
    public EndowmentPolicyDto inquireEndowment(Integer customerNumber, Integer policyNumber) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "E", "Endowment");
        EndowmentEntity e = endowmentRepo.findById(policyNumber)
                .orElseThrow(() -> GenAppException.notFound("Endowment policy " + policyNumber + " not found"));
        return toEndowmentDto(p, e);
    }

    @Transactional
    public synchronized EndowmentPolicyDto addEndowment(EndowmentPolicyDto dto) {
        requireCustomer(dto.customerNumber());
        int nextId = nextPolicyNumber();
        PolicyEntity p = createBasePolicy(nextId, dto.customerNumber(), dto.issueDate(), dto.expiryDate(),
                "E", dto.brokerId(), dto.brokersReference(), dto.payment());
        EndowmentEntity e = new EndowmentEntity();
        e.setPolicyNumber(nextId);
        applyEndowmentFields(e, dto);
        endowmentRepo.save(e);
        return toEndowmentDto(p, e);
    }

    @Transactional
    public EndowmentPolicyDto updateEndowment(Integer customerNumber, Integer policyNumber, EndowmentPolicyDto dto) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "E", "Endowment");
        verifyLastChanged(p, dto.lastChanged());
        EndowmentEntity e = endowmentRepo.findById(policyNumber)
                .orElseThrow(() -> GenAppException.notFound("Endowment policy " + policyNumber + " not found"));
        applyEndowmentFields(e, dto);
        endowmentRepo.save(e);
        updateBasePolicy(p, dto.issueDate(), dto.expiryDate(), dto.brokerId(), dto.brokersReference(), dto.payment());
        return toEndowmentDto(p, e);
    }

    @Transactional
    public void deleteEndowment(Integer customerNumber, Integer policyNumber) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "E", "Endowment");
        claimRepo.deleteByPolicyNumber(policyNumber);
        endowmentRepo.deleteById(policyNumber);
        policyRepo.delete(p);
    }

    // ==================== HOUSE (SSP3) ====================

    @Transactional(readOnly = true)
    public HousePolicyDto inquireHouse(Integer customerNumber, Integer policyNumber) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "H", "House");
        HouseEntity h = houseRepo.findById(policyNumber)
                .orElseThrow(() -> GenAppException.notFound("House policy " + policyNumber + " not found"));
        return toHouseDto(p, h);
    }

    @Transactional
    public synchronized HousePolicyDto addHouse(HousePolicyDto dto) {
        requireCustomer(dto.customerNumber());
        int nextId = nextPolicyNumber();
        PolicyEntity p = createBasePolicy(nextId, dto.customerNumber(), dto.issueDate(), dto.expiryDate(),
                "H", dto.brokerId(), dto.brokersReference(), dto.payment());
        HouseEntity h = new HouseEntity();
        h.setPolicyNumber(nextId);
        applyHouseFields(h, dto);
        houseRepo.save(h);
        return toHouseDto(p, h);
    }

    @Transactional
    public HousePolicyDto updateHouse(Integer customerNumber, Integer policyNumber, HousePolicyDto dto) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "H", "House");
        verifyLastChanged(p, dto.lastChanged());
        HouseEntity h = houseRepo.findById(policyNumber)
                .orElseThrow(() -> GenAppException.notFound("House policy " + policyNumber + " not found"));
        applyHouseFields(h, dto);
        houseRepo.save(h);
        updateBasePolicy(p, dto.issueDate(), dto.expiryDate(), dto.brokerId(), dto.brokersReference(), dto.payment());
        return toHouseDto(p, h);
    }

    @Transactional
    public void deleteHouse(Integer customerNumber, Integer policyNumber) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "H", "House");
        claimRepo.deleteByPolicyNumber(policyNumber);
        houseRepo.deleteById(policyNumber);
        policyRepo.delete(p);
    }

    // ==================== COMMERCIAL (SSP4) ====================

    @Transactional(readOnly = true)
    public CommercialPolicyDto inquireCommercialExact(Integer customerNumber, Integer policyNumber) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "C", "Commercial");
        CommercialEntity c = commercialRepo.findById(policyNumber)
                .orElseThrow(() -> GenAppException.notFound("Commercial policy " + policyNumber + " not found"));
        return toCommercialDto(p, c);
    }

    @Transactional(readOnly = true)
    public List<CommercialPolicyDto> searchCommercial(Integer customerNumber, Integer policyNumber, String postcode) {
        // 01ICOM: customer + policy
        if (customerNumber != null && policyNumber != null) {
            return List.of(inquireCommercialExact(customerNumber, policyNumber));
        }
        // 02ICOM: policy number only
        if (policyNumber != null) {
            PolicyEntity p = policyRepo.findByPolicyNumberAndPolicyType(policyNumber, "C")
                    .orElseThrow(() -> GenAppException.notFound("Commercial policy " + policyNumber + " not found"));
            CommercialEntity c = commercialRepo.findById(policyNumber)
                    .orElseThrow(() -> GenAppException.notFound("Commercial policy " + policyNumber + " not found"));
            return List.of(toCommercialDto(p, c));
        }
        // 03ICOM: customer number only
        if (customerNumber != null) {
            List<PolicyEntity> policies = policyRepo.findByCustomerNumberAndPolicyTypeOrderByPolicyNumberAsc(customerNumber, "C");
            if (policies.isEmpty()) {
                throw GenAppException.notFound("No commercial policies found for customer " + customerNumber);
            }
            return policies.stream()
                    .map(p -> commercialRepo.findById(p.getPolicyNumber()).map(c -> toCommercialDto(p, c)).orElse(null))
                    .filter(dto -> dto != null)
                    .toList();
        }
        // 05ICOM: postcode / zipcode only
        if (postcode != null && !postcode.isBlank()) {
            String normalized = postcode.trim().toUpperCase(Locale.ROOT);
            List<CommercialEntity> matches = commercialRepo.findByZipcodeIgnoreCaseOrderByPolicyNumberAsc(normalized);
            if (matches.isEmpty()) {
                throw GenAppException.notFound("No commercial policies found for postcode " + normalized);
            }
            return matches.stream()
                    .map(c -> policyRepo.findById(c.getPolicyNumber()).map(p -> toCommercialDto(p, c)).orElse(null))
                    .filter(dto -> dto != null)
                    .toList();
        }
        throw GenAppException.validation("Provide customerNumber, policyNumber, or postcode for commercial search");
    }

    @Transactional
    public synchronized CommercialPolicyDto addCommercial(CommercialPolicyDto dto) {
        requireCustomer(dto.customerNumber());
        int nextId = nextPolicyNumber();
        PolicyEntity p = createBasePolicy(nextId, dto.customerNumber(), dto.issueDate(), dto.expiryDate(),
                "C", 0, "", 0);
        CommercialEntity c = new CommercialEntity();
        c.setPolicyNumber(nextId);
        c.setRequestDate(dto.requestDate() != null && !dto.requestDate().isBlank()
                ? dto.requestDate().trim()
                : nextTimestamp(null));
        c.setStartDate(dto.startDate() != null ? dto.startDate() : dto.issueDate());
        c.setRenewalDate(dto.renewalDate() != null ? dto.renewalDate() : dto.expiryDate());
        c.setAddress(clean(dto.address()));
        c.setZipcode(clean(dto.zipcode()).toUpperCase(Locale.ROOT));
        c.setLatitudeN(clean(dto.latitudeN()));
        c.setLongitudeW(clean(dto.longitudeW()));
        c.setCustomer(clean(dto.customer()));
        c.setPropertyType(clean(dto.propertyType()));
        c.setFirePeril(dto.firePeril() != null ? dto.firePeril() : (short) 0);
        c.setFirePremium(dto.firePremium() != null ? dto.firePremium() : 0);
        c.setCrimePeril(dto.crimePeril() != null ? dto.crimePeril() : (short) 0);
        c.setCrimePremium(dto.crimePremium() != null ? dto.crimePremium() : 0);
        c.setFloodPeril(dto.floodPeril() != null ? dto.floodPeril() : (short) 0);
        c.setFloodPremium(dto.floodPremium() != null ? dto.floodPremium() : 0);
        c.setWeatherPeril(dto.weatherPeril() != null ? dto.weatherPeril() : (short) 0);
        c.setWeatherPremium(dto.weatherPremium() != null ? dto.weatherPremium() : 0);
        c.setStatus(dto.status() != null ? dto.status() : (short) 1);
        c.setRejectionReason(clean(dto.rejectionReason()).isEmpty() ? "ACTIVE" : clean(dto.rejectionReason()));
        commercialRepo.save(c);
        return toCommercialDto(p, c);
    }

    @Transactional
    public void deleteCommercial(Integer customerNumber, Integer policyNumber) {
        PolicyEntity p = findPolicy(customerNumber, policyNumber, "C", "Commercial");
        claimRepo.deleteByPolicyNumber(policyNumber);
        commercialRepo.deleteById(policyNumber);
        policyRepo.delete(p);
    }

    // ==================== HELPERS ====================

    private void requireCustomer(Integer customerNumber) {
        if (!customerRepo.existsById(customerNumber)) {
            throw GenAppException.foreignKeyViolation("Customer " + customerNumber + " does not exist (FK violation)");
        }
    }

    private PolicyEntity findPolicy(Integer customerNumber, Integer policyNumber, String type, String label) {
        return policyRepo.findByCustomerNumberAndPolicyNumberAndPolicyType(customerNumber, policyNumber, type)
                .orElseThrow(() -> GenAppException.notFound(
                        label + " policy " + policyNumber + " for customer " + customerNumber + " not found"));
    }

    private void verifyLastChanged(PolicyEntity policy, String incomingLastChanged) {
        if (incomingLastChanged == null || incomingLastChanged.isBlank()
                || !incomingLastChanged.trim().equals(policy.getLastChanged())) {
            throw GenAppException.conflict(
                    "Optimistic concurrency conflict: policy " + policy.getPolicyNumber()
                            + " has been modified since last inquiry");
        }
    }

    private int nextPolicyNumber() {
        return Math.max(MIN_GENERATED_ID, policyRepo.findMaxPolicyNumber() + 1);
    }

    private PolicyEntity createBasePolicy(
            int policyNumber, Integer customerNumber,
            java.time.LocalDate issueDate, java.time.LocalDate expiryDate,
            String policyType, Integer brokerId, String brokersReference, Integer payment) {
        PolicyEntity p = new PolicyEntity();
        p.setPolicyNumber(policyNumber);
        p.setCustomerNumber(customerNumber);
        p.setIssueDate(issueDate);
        p.setExpiryDate(expiryDate);
        p.setPolicyType(policyType);
        p.setLastChanged(nextTimestamp(null));
        p.setBrokerId(brokerId != null ? brokerId : 0);
        p.setBrokersReference(clean(brokersReference));
        p.setPayment(payment != null ? payment : 0);
        p.setCommission((short) 0);
        return policyRepo.save(p);
    }

    private void updateBasePolicy(
            PolicyEntity p, java.time.LocalDate issueDate, java.time.LocalDate expiryDate,
            Integer brokerId, String brokersReference, Integer payment) {
        p.setIssueDate(issueDate);
        p.setExpiryDate(expiryDate);
        p.setLastChanged(nextTimestamp(p.getLastChanged()));
        if (brokerId != null) p.setBrokerId(brokerId);
        if (brokersReference != null) p.setBrokersReference(clean(brokersReference));
        if (payment != null) p.setPayment(payment);
        policyRepo.save(p);
    }

    private String nextTimestamp(String previous) {
        LocalDateTime now = LocalDateTime.now();
        String candidate = now.format(TS_FMT);
        if (candidate.equals(previous)) {
            candidate = now.plusNanos(1_000).format(TS_FMT);
        }
        return candidate;
    }

    private void applyMotorFields(MotorEntity m, MotorPolicyDto dto) {
        m.setMake(clean(dto.make()));
        m.setModel(clean(dto.model()));
        m.setValue(dto.value());
        m.setRegNumber(clean(dto.regNumber()).toUpperCase(Locale.ROOT));
        m.setColour(clean(dto.colour()));
        m.setCc(dto.cc());
        m.setYearOfManufacture(dto.yearOfManufacture());
        m.setPremium(dto.premium());
        m.setAccidents(dto.accidents());
    }

    private void applyEndowmentFields(EndowmentEntity e, EndowmentPolicyDto dto) {
        e.setWithProfits(clean(dto.withProfits()).toUpperCase(Locale.ROOT));
        e.setEquities(clean(dto.equities()).toUpperCase(Locale.ROOT));
        e.setManagedFund(clean(dto.managedFund()).toUpperCase(Locale.ROOT));
        e.setFundName(clean(dto.fundName()));
        e.setTerm(dto.term());
        e.setSumAssured(dto.sumAssured());
        e.setLifeAssured(clean(dto.lifeAssured()));
        e.setPaddingData(dto.paddingData());
    }

    private void applyHouseFields(HouseEntity h, HousePolicyDto dto) {
        h.setPropertyType(clean(dto.propertyType()));
        h.setBedrooms(dto.bedrooms());
        h.setValue(dto.value());
        h.setHouseName(clean(dto.houseName()));
        h.setHouseNumber(clean(dto.houseNumber()));
        h.setPostcode(clean(dto.postcode()).toUpperCase(Locale.ROOT));
    }

    private MotorPolicyDto toMotorDto(PolicyEntity p, MotorEntity m) {
        return new MotorPolicyDto(
                p.getPolicyNumber(), p.getCustomerNumber(), p.getIssueDate(), p.getExpiryDate(),
                p.getLastChanged(), p.getBrokerId(), clean(p.getBrokersReference()), p.getPayment(),
                clean(m.getMake()), clean(m.getModel()), m.getValue(), clean(m.getRegNumber()),
                clean(m.getColour()), m.getCc(), m.getYearOfManufacture(), m.getPremium(), m.getAccidents()
        );
    }

    private EndowmentPolicyDto toEndowmentDto(PolicyEntity p, EndowmentEntity e) {
        return new EndowmentPolicyDto(
                p.getPolicyNumber(), p.getCustomerNumber(), p.getIssueDate(), p.getExpiryDate(),
                p.getLastChanged(), p.getBrokerId(), clean(p.getBrokersReference()), p.getPayment(),
                clean(e.getWithProfits()), clean(e.getEquities()), clean(e.getManagedFund()),
                clean(e.getFundName()), e.getTerm(), e.getSumAssured(), clean(e.getLifeAssured()),
                e.getPaddingData()
        );
    }

    private HousePolicyDto toHouseDto(PolicyEntity p, HouseEntity h) {
        return new HousePolicyDto(
                p.getPolicyNumber(), p.getCustomerNumber(), p.getIssueDate(), p.getExpiryDate(),
                p.getLastChanged(), p.getBrokerId(), clean(p.getBrokersReference()), p.getPayment(),
                clean(h.getPropertyType()), h.getBedrooms(), h.getValue(),
                clean(h.getHouseName()), clean(h.getHouseNumber()), clean(h.getPostcode())
        );
    }

    private CommercialPolicyDto toCommercialDto(PolicyEntity p, CommercialEntity c) {
        return new CommercialPolicyDto(
                p.getPolicyNumber(), p.getCustomerNumber(), p.getIssueDate(), p.getExpiryDate(),
                p.getLastChanged(), clean(c.getRequestDate()), c.getStartDate(), c.getRenewalDate(),
                clean(c.getAddress()), clean(c.getZipcode()), clean(c.getLatitudeN()), clean(c.getLongitudeW()),
                clean(c.getCustomer()), clean(c.getPropertyType()),
                c.getFirePeril(), c.getFirePremium(), c.getCrimePeril(), c.getCrimePremium(),
                c.getFloodPeril(), c.getFloodPremium(), c.getWeatherPeril(), c.getWeatherPremium(),
                c.getStatus(), clean(c.getRejectionReason())
        );
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
