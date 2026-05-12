package com.re.project_java_web.controller.doctor;

import com.re.project_java_web.model.dto.request.ExaminationRequest;
import com.re.project_java_web.model.entity.Appointment;
import com.re.project_java_web.repository.AppointmentRepository;
import com.re.project_java_web.repository.MedicineRepository;
import com.re.project_java_web.service.doctor.ExaminationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorExaminationController {

    private final AppointmentRepository appointmentRepository;
    private final MedicineRepository medicineRepository;
    private final ExaminationService examinationService;


    @GetMapping("/examination/{appointmentId}")
    public String showExaminationPage(@PathVariable Integer appointmentId, Model model, RedirectAttributes redirectAttributes) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(appointmentId);
        if (appointmentOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy ca khám này!");
            return "redirect:/doctor/appointments";
        }

        // THÊM ĐOẠN NÀY: Khởi tạo DTO rỗng để Thymeleaf có cái map dữ liệu
        if (!model.containsAttribute("examinationRequest")) {
            ExaminationRequest req = new ExaminationRequest();
            req.setAppointmentId(appointmentId);
            model.addAttribute("examinationRequest", req);
        }

        model.addAttribute("appointment", appointmentOpt.get());
        model.addAttribute("medicines", medicineRepository.findAll());
        return "doctor/DoctorExamination";
    }

    @PostMapping("/examination/save")
    public String saveExamination(@Valid @ModelAttribute("examinationRequest") ExaminationRequest request,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {

        // NẾU CÓ LỖI TỪ DTO -> TRẢ THẲNG VỀ HTML
        if (bindingResult.hasErrors()) {
            model.addAttribute("appointment", appointmentRepository.findById(request.getAppointmentId()).orElse(null));
            model.addAttribute("medicines", medicineRepository.findAll());
            return "doctor/DoctorExamination";
        }

        try {
            examinationService.processExamination(request);
            redirectAttributes.addFlashAttribute("successMessage", "Đã lưu hồ sơ bệnh án và đơn thuốc thành công!");
            return "redirect:/doctor/appointments";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/doctor/examination/" + request.getAppointmentId();
        }
    }
}