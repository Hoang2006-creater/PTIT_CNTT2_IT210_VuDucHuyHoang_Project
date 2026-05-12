package com.re.project_java_web.controller.admin;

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
@RequestMapping("/admin/prescriptions")
@RequiredArgsConstructor
public class AdminPrescriptionController {

    private final PrescriptionRepository prescriptionRepository;

    // 1. Hiển thị danh sách Đơn thuốc chờ phát
    @GetMapping
    public String showPendingPrescriptions(HttpSession session, Model model) {
        // (Tùy chọn) Kiểm tra quyền Admin hoặc Bác sĩ
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null || (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.DOCTOR)) {
            return "redirect:/auth/login";
        }

        // Lấy tất cả đơn thuốc có trạng thái PENDING
        List<Prescription> pendingList = prescriptionRepository.findByStatusOrderByMedicalRecordIdDesc("PENDING");

        // Lấy lịch sử các đơn đã phát (để hiện tab Lịch sử)
        List<Prescription> dispensedList = prescriptionRepository.findByStatusOrderByMedicalRecordIdDesc("DISPENSED");

        model.addAttribute("pendingList", pendingList);
        model.addAttribute("dispensedList", dispensedList);

        return "admin/PrescriptionManagement";
    }

    // 2. Xử lý khi Admin bấm nút "Xác nhận phát thuốc"
    @PostMapping("/dispense")
    public String dispensePrescription(@RequestParam("prescriptionId") Integer prescriptionId,
                                       RedirectAttributes ra) {

        Optional<Prescription> opt = prescriptionRepository.findById(prescriptionId);

        if (opt.isPresent()) {
            Prescription prescription = opt.get();

            if ("PENDING".equals(prescription.getStatus())) {
                // Đổi trạng thái thành Đã cấp phát
                prescription.setStatus("DISPENSED");
                prescriptionRepository.save(prescription);

                ra.addFlashAttribute("successMessage", "Đã cấp phát thuốc thành công cho Mã đơn #" + prescriptionId);
            } else {
                ra.addFlashAttribute("errorMessage", "Đơn thuốc này đã được xử lý trước đó!");
            }
        } else {
            ra.addFlashAttribute("errorMessage", "Không tìm thấy đơn thuốc!");
        }

        return "redirect:/admin/prescriptions";
    }
}