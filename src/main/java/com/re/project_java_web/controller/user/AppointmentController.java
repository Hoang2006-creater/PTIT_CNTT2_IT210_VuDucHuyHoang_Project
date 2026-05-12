package com.re.project_java_web.controller.user;

import com.re.project_java_web.model.dto.request.AppointmentRequest;
import com.re.project_java_web.model.entity.User;
import com.re.project_java_web.service.doctor.DoctorService;
import com.re.project_java_web.service.user.AppointmentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/patient/appointment")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final DoctorService doctorService;

    @GetMapping
    public String showBookingPage(
            @RequestParam(value = "specialtyId", required = false) Integer specialtyId,
            Model model) {

        model.addAttribute("specialties", doctorService.getAllSpecialties());

        if (specialtyId != null) {
            model.addAttribute("selectedSpecId", specialtyId);
            model.addAttribute("doctors", doctorService.getDoctorsBySpecialty(specialtyId));
        }

        if (!model.containsAttribute("appointmentRequest")) {
            model.addAttribute("appointmentRequest", new AppointmentRequest());
        }

        return "user/Appointment";
    }

    @PostMapping("/save")
    public String saveAppointment(@Valid @ModelAttribute("appointmentRequest") AppointmentRequest appointmentRequest,
                                  BindingResult bindingResult,
                                  Model model,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {

            // Phải nạp lại danh sách chuyên khoa vào Model để giao diện không bị trắng dropdown
            model.addAttribute("specialties", doctorService.getAllSpecialties());

            // Nếu khách đã chọn chuyên khoa rồi, nạp lại danh sách bác sĩ của khoa đó
            if (appointmentRequest.getSpecialty() != null && !appointmentRequest.getSpecialty().isEmpty()) {
                try {
                    Integer specId = Integer.parseInt(appointmentRequest.getSpecialty());
                    model.addAttribute("doctors", doctorService.getDoctorsBySpecialty(specId));
                    model.addAttribute("selectedSpecId", specId);
                } catch (Exception ignored) {
                }
            }

            return "user/Appointment";
        }

        try {
            User currentUser = (User) session.getAttribute("user");

            if (currentUser == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng đăng nhập để đặt lịch!");
                return "redirect:/login";
            }

            appointmentService.bookAppointment(appointmentRequest, currentUser.getId());

            redirectAttributes.addFlashAttribute("successMessage", "Đặt lịch khám thành công!");
            return "redirect:/patient/dashboard";

        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/patient/appointment";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đã xảy ra lỗi hệ thống: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/patient/appointment";
        }
    }
}