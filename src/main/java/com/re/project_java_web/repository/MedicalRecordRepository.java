package com.re.project_java_web.repository;


import com.re.project_java_web.model.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Integer> {

    // Tìm hồ sơ bệnh án dựa vào ID của ca khám
    Optional<MedicalRecord> findByAppointmentId(Integer appointmentId);
}