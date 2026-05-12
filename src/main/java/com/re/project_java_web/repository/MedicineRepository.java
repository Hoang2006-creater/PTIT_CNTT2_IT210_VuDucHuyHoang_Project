package com.re.project_java_web.repository;

import com.re.project_java_web.model.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicineRepository extends JpaRepository<Medicine, Integer> {
    Optional<Medicine> findByNameAndPrice(String name, Double price);
}
