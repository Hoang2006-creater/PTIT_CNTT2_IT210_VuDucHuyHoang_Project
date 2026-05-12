package com.re.project_java_web.controller.user;

import com.re.project_java_web.model.dto.Response.MedicalRecordDTO;
import com.re.project_java_web.model.entity.*;
import com.re.project_java_web.repository.AppointmentRepository;
import com.re.project_java_web.repository.MedicalRecordRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class PatientMedicalRecordController {

    private final AppointmentRepository appointmentRepository;
    // Khai báo thêm Repository của Bệnh án
    private final MedicalRecordRepository medicalRecordRepository;

    @GetMapping("/medical-records")
    public String showMedicalRecords(HttpSession session, Model model) {

        User currentPatient = (User) session.getAttribute("user");
        if (currentPatient == null || currentPatient.getRole() != Role.PATIENT) {
            return "redirect:/auth/login";
        }

        // 1. Tìm các ca khám có trạng thái "DONE" của bệnh nhân này
        List<Appointment> historyAppointments = appointmentRepository
                .findByPatientIdAndStatusOrderByAppointmentTimeDesc(currentPatient.getId(), "DONE");

        // 2. Chuyển đổi dữ liệu sang DTO
        List<MedicalRecordDTO> records = new ArrayList<>();

        for (Appointment app : historyAppointments) {
            LocalDateTime examTime = app.getAppointmentTime();

            Optional<MedicalRecord> recordOpt = medicalRecordRepository.findByAppointmentId(app.getId());
            String diagnosis = recordOpt.isPresent() ? recordOpt.get().getDiagnosis() : "Bác sĩ chưa cập nhật kết luận";

// KHÚC MỚI: Móc danh sách thuốc từ MedicalRecord ra (Nếu có)
            List<MedicalRecordDTO.PrescriptionItemDTO> medicineList = new ArrayList<>();

            if (recordOpt.isPresent() && recordOpt.get().getPrescription() != null) {
                // Duyệt qua từng chi tiết của đơn thuốc
                for (PrescriptionDetail detail : recordOpt.get().getPrescription().getDetails()) {
                    medicineList.add(MedicalRecordDTO.PrescriptionItemDTO.builder()
                            .name(detail.getMedicine().getName())
                            .quantity(detail.getQuantity())
                            .build());
                }
            }

            MedicalRecordDTO dto = MedicalRecordDTO.builder()
                    .appointmentId(app.getId())
                    .date(examTime.toLocalDate())
                    .time(examTime.format(DateTimeFormatter.ofPattern("HH:mm")))
                    .doctorName("BS. " + app.getDoctor().getUser().getProfile().getFullName())
                    .specialty(app.getDoctor().getSpecialty() != null ? app.getDoctor().getSpecialty().getName() : "Đa Khoa")
                    .diagnosis(diagnosis)
                    .note(app.getNote() != null ? app.getNote() : "Không có ghi chú")
                    .medicines(medicineList)
                    .build();

            records.add(dto);
        }

        model.addAttribute("records", records);
        return "user/MedicalRecords";
    }
}