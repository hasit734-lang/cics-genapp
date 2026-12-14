package com.genapp.repository;

import com.genapp.entity.PolicyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PolicyRepository extends JpaRepository<PolicyEntity, Integer> {
    @Query("SELECT COALESCE(MAX(p.policyNumber), 0) FROM PolicyEntity p")
    Integer findMaxPolicyNumber();

    Optional<PolicyEntity> findByCustomerNumberAndPolicyNumberAndPolicyType(
            Integer customerNumber, Integer policyNumber, String policyType);

    Optional<PolicyEntity> findByPolicyNumberAndPolicyType(Integer policyNumber, String policyType);

    List<PolicyEntity> findByCustomerNumberAndPolicyTypeOrderByPolicyNumberAsc(
            Integer customerNumber, String policyType);

    long countByCustomerNumber(Integer customerNumber);
}
