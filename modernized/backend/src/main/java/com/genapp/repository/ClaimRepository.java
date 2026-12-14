package com.genapp.repository;

import com.genapp.entity.ClaimEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<ClaimEntity, Integer> {
    void deleteByPolicyNumber(Integer policyNumber);
}
