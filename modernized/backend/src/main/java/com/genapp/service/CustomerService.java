package com.genapp.service;

import com.genapp.common.GenAppException;
import com.genapp.config.DataSeeder;
import com.genapp.dto.CustomerDto;
import com.genapp.entity.CustomerEntity;
import com.genapp.entity.CustomerSecureEntity;
import com.genapp.repository.CustomerRepository;
import com.genapp.repository.CustomerSecureRepository;
import com.genapp.repository.PolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class CustomerService {
    private static final int MIN_GENERATED_ID = 1_000_001;

    private final CustomerRepository customerRepo;
    private final CustomerSecureRepository customerSecureRepo;
    private final PolicyRepository policyRepo;

    public CustomerService(
            CustomerRepository customerRepo,
            CustomerSecureRepository customerSecureRepo,
            PolicyRepository policyRepo) {
        this.customerRepo = customerRepo;
        this.customerSecureRepo = customerSecureRepo;
        this.policyRepo = policyRepo;
    }

    @Transactional(readOnly = true)
    public CustomerDto inquire(Integer customerNumber) {
        CustomerEntity entity = customerRepo.findById(customerNumber)
                .orElseThrow(() -> GenAppException.notFound("Customer " + customerNumber + " not found"));
        return toDto(entity);
    }

    @Transactional
    public synchronized CustomerDto add(CustomerDto dto) {
        int nextId = Math.max(MIN_GENERATED_ID, customerRepo.findMaxCustomerNumber() + 1);
        CustomerEntity entity = new CustomerEntity();
        entity.setCustomerNumber(nextId);
        applyFields(entity, dto);
        customerRepo.save(entity);

        CustomerSecureEntity sec = new CustomerSecureEntity();
        sec.setCustomerNumber(nextId);
        sec.setCustomerPass(DataSeeder.DEFAULT_PASS_HASH);
        sec.setStateIndicator("N");
        sec.setPassChanges(0);
        customerSecureRepo.save(sec);

        return toDto(entity);
    }

    @Transactional
    public CustomerDto update(Integer customerNumber, CustomerDto dto) {
        CustomerEntity entity = customerRepo.findById(customerNumber)
                .orElseThrow(() -> GenAppException.notFound("Customer " + customerNumber + " not found"));
        applyFields(entity, dto);
        customerRepo.save(entity);
        return toDto(entity);
    }

    private void applyFields(CustomerEntity entity, CustomerDto dto) {
        entity.setFirstName(clean(dto.firstName()));
        entity.setLastName(clean(dto.lastName()));
        entity.setDateOfBirth(dto.dateOfBirth());
        entity.setHouseName(clean(dto.houseName()));
        entity.setHouseNumber(clean(dto.houseNumber()));
        entity.setPostcode(clean(dto.postcode()).toUpperCase(Locale.ROOT));
        entity.setPhoneHome(clean(dto.phoneHome()));
        entity.setPhoneMobile(clean(dto.phoneMobile()));
        entity.setEmailAddress(clean(dto.emailAddress()));
    }

    private CustomerDto toDto(CustomerEntity e) {
        long count = policyRepo.countByCustomerNumber(e.getCustomerNumber());
        return new CustomerDto(
                e.getCustomerNumber(),
                clean(e.getFirstName()),
                clean(e.getLastName()),
                e.getDateOfBirth(),
                clean(e.getHouseName()),
                clean(e.getHouseNumber()),
                clean(e.getPostcode()),
                clean(e.getPhoneHome()),
                clean(e.getPhoneMobile()),
                clean(e.getEmailAddress()),
                count
        );
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
