package com.re.project_java_web.controller.doctor;

import com.re.project_java_web.model.entity.Prescription;
import com.re.project_java_web.model.entity.Role;
import com.re.project_java_web.model.entity.User;
import com.re.project_java_web.repository.PrescriptionRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/doctor/prescriptions")
@RequiredArgsConstructor
public class DoctorPrescriptionController {

    private final PrescriptionRepository prescriptionRepository;

    // 1. Hiển thị giao diện cấp phát thuốc của Bác sĩ
    @GetMapping
    public String showPendingPrescriptions(HttpSession session, Model model) {

        User currentUser = (User) session.getAttribute("user");
        // Chỉ cho phép DOCTOR truy cập
        if (currentUser == null || currentUser.getRole() != Role.DOCTOR) {
            return "redirect:/auth/login";
        }

        // Lấy danh sách đơn thuốc đang chờ
        List<Prescription> pendingList = prescriptionRepository.findByStatusOrderByMedicalRecordIdDesc("PENDING");
        model.addAttribute("pendingList", pendingList);

        return "doctor/DoctorPrescriptionManagement";
    }

    // 2. Xử lý logic khi Bác sĩ bấm nút "Xác nhận phát thuốc"
    @PostMapping("/dispense")
    public String dispensePrescription(@RequestParam("medicalRecordId") Integer medicalRecordId, RedirectAttributes ra) {
        Optional<Prescription> opt = prescriptionRepository.findById(medicalRecordId);

        if (opt.isPresent()) {
            Prescription prescription = opt.get();
            if ("PENDING".equals(prescription.getStatus())) {
                prescription.setStatus("DISPENSED");
                prescriptionRepository.save(prescription);
                ra.addFlashAttribute("successMessage", "Đã cấp phát thuốc thành công cho Mã đơn #" + medicalRecordId); // <--- SỬA Ở ĐÂY
            } else {
                ra.addFlashAttribute("errorMessage", "Đơn thuốc này đã được xử lý trước đó!");
            }
        } else {
            ra.addFlashAttribute("errorMessage", "Không tìm thấy đơn thuốc!");
        }

        return "redirect:/doctor/prescriptions";
    }
}