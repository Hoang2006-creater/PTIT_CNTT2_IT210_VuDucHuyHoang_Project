package com.re.project_java_web.repository;

import com.re.project_java_web.model.dto.Response.MonthlyRevenueDTO;
import com.re.project_java_web.model.dto.Response.TopDoctorDTO;
import com.re.project_java_web.model.entity.Appointment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {
    boolean existsByDoctor_UserIdAndAppointmentTimeAndStatusNot(
            Integer doctorId,
            LocalDateTime time,
            String status
    );
    List<Appointment> findByDoctor_User_Id(Integer userId);
    List<Appointment> findByPatientIdAndStatus(Integer patientId, String status);
    // Tìm kiếm ca khám đã hoàn tất và sắp xếp
    List<Appointment> findByPatientIdAndStatusOrderByAppointmentTimeDesc(Integer patientId, String status);

    // 1. TOP BÁC SĨ (Dùng JPQL + Truyền Pageable để lấy Limit 5)
    @Query("SELECT a.doctor.user.profile.fullName AS doctorName, COUNT(a.id) AS totalAppointments " +
            "FROM Appointment a " +
            "WHERE a.status = 'DONE' " +
            "GROUP BY a.doctor.user.profile.fullName " +
            "ORDER BY totalAppointments DESC")
    List<TopDoctorDTO> getTopDoctors(Pageable pageable);

    // 2. DOANH THU THEO THÁNG (Dùng Native SQL để gọi hàm MONTH() của Database)
    // Doanh thu = Số lượng thuốc * Đơn giá thuốc
    @Query(value = "SELECT MONTH(a.appointment_time) AS month, SUM(pd.quantity * m.price) AS totalRevenue " +
            "FROM appointments a " +
            "JOIN medical_records mr ON a.id = mr.appointment_id " +
            "JOIN prescriptions p ON mr.appointment_id = p.medical_record_id " +
            "JOIN prescription_details pd ON p.medical_record_id = pd.prescription_id " +
            "JOIN medicines m ON pd.medicine_id = m.id " +
            "WHERE a.status = 'DONE' AND p.status = 'DISPENSED' AND YEAR(a.appointment_time) = :year " +
            "GROUP BY MONTH(a.appointment_time) " +
            "ORDER BY month", nativeQuery = true)
    List<MonthlyRevenueDTO> getMonthlyRevenue(@Param("year") int year);
}