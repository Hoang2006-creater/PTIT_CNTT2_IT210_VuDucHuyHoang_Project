package com.re.project_java_web.repository;

import com.re.project_java_web.model.entity.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Integer> {

    // Tìm đơn thuốc theo trạng thái, sắp xếp giảm dần theo ID (đơn mới nhất lên đầu)
    List<Prescription> findByStatusOrderByMedicalRecordIdDesc(String status);
}