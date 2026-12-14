package com.genapp.repository;

import com.genapp.entity.CustomerSecureEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerSecureRepository extends JpaRepository<CustomerSecureEntity, Integer> {
}
