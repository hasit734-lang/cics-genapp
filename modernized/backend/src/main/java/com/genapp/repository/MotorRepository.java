package com.genapp.repository;

import com.genapp.entity.MotorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MotorRepository extends JpaRepository<MotorEntity, Integer> {
}
