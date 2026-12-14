package com.genapp.repository;

import com.genapp.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Integer> {
    @Query("SELECT COALESCE(MAX(c.customerNumber), 0) FROM CustomerEntity c")
    Integer findMaxCustomerNumber();
}
