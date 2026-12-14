package com.genapp.repository;

import com.genapp.entity.CommercialEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommercialRepository extends JpaRepository<CommercialEntity, Integer> {
    List<CommercialEntity> findByZipcodeIgnoreCaseOrderByPolicyNumberAsc(String zipcode);
}
