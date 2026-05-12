package com.re.project_java_web.controller.user;

import com.re.project_java_web.model.dto.Response.UpcomingAppointmentDTO;
import com.re.project_java_web.model.entity.Appointment;
import com.re.project_java_web.model.entity.Role;
import com.re.project_java_web.model.entity.User;
import com.re.project_java_web.repository.AppointmentRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class PatientDashboardController {

    private final AppointmentRepository appointmentRepository;

    @GetMapping("/patient/dashboard")
    public String showPatientDashboard(HttpSession session, Model model) {
        // Lấy thông tin User đang đăng nhập
        User currentPatient = (User) session.getAttribute("user");

        // Kiểm tra xem đã đăng nhập chưa và có đúng là PATIENT không
        if (currentPatient == null || currentPatient.getRole() != Role.PATIENT) {
            return "redirect:/auth/login";
        }

        // Set tên bệnh nhân vào session để file HTML gọi ${session.patientName} hiển thị được
        session.setAttribute("patientName", currentPatient.getUsername());

        // Truy vấn database: Tìm các lịch khám của bệnh nhân này đang ở trạng thái PENDINGé
        List<Appointment> rawAppointments = appointmentRepository.findByPatientIdAndStatus(currentPatient.getId(), "PENDING");

        // Chuyển đổi dữ liệu từ Entity sang DTO để hiển thị đẹp trên HTML
        List<UpcomingAppointmentDTO> upcomingAppointments = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Appointment app : rawAppointments) {
            LocalDateTime examTime = app.getAppointmentTime();

            // Tính toán xem còn cách giờ khám bao nhiêu lâu. Nếu > 24 tiếng thì cho phép hủy (true)
            boolean isCanCancel = examTime.isAfter(now.plusHours(24));

            UpcomingAppointmentDTO dto = UpcomingAppointmentDTO.builder()
                    .id(app.getId())
                    .date(examTime.toLocalDate())
                    // Tự động format giờ (Ví dụ: 08:00 - 09:00) dựa trên giờ khám
                    .time(examTime.format(DateTimeFormatter.ofPattern("HH:mm")) + " - " + examTime.plusHours(1).format(DateTimeFormatter.ofPattern("HH:mm")))
                    // Giả sử bác sĩ thuộc một chuyên khoa nào đó. Nếu DB chưa có thì bạn hardcode tạm
                    .specialty(app.getDoctor() != null ? app.getDoctor().getSpecialty().getName() : "Khám Tổng Quát")
                    .doctorName("BS. " + app.getDoctor().getUser().getUsername())
                    .canCancel(isCanCancel)
                    .build();

            upcomingAppointments.add(dto);
        }

        model.addAttribute("upcomingAppointments", upcomingAppointments);
        return "user/Dashboard";
    }

    // 2. Xử lý logic khi bệnh nhân bấm nút "Xác nhận hủy lịch" ở cái Modal
    @PostMapping("/patient/appointment/cancel")
    public String cancelBooking(@RequestParam("bookingId") Integer bookingId,
                                @RequestParam(value = "reason", required = false) String reason,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        User currentPatient = (User) session.getAttribute("user");
        if (currentPatient == null) return "redirect:/auth/login";

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(bookingId);

        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();

            // Kiểm tra bảo mật: Bệnh nhân chỉ được hủy lịch của chính mình
            if (!appointment.getPatient().getId().equals(currentPatient.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Bạn không có quyền thao tác trên lịch khám này!");
                return "redirect:/dashboard";
            }

            // Kiểm tra lại rule 24h ở Backend
            if (appointment.getAppointmentTime().isBefore(LocalDateTime.now().plusHours(24))) {
                redirectAttributes.addFlashAttribute("errorMessage", "Đã quá hạn hủy lịch! Bạn chỉ có thể hủy trước 24 giờ.");
                return "redirect:/dashboard";
            }

            // Đổi trạng thái thành CANCELLED và lưu lại ghi chú lý do hủy
            appointment.setStatus("CANCELLED");
            if (reason != null && !reason.trim().isEmpty()) {
                appointment.setNote("Bệnh nhân hủy lịch: " + reason);
            }
            appointmentRepository.save(appointment);

            redirectAttributes.addFlashAttribute("successMessage", "Bạn đã hủy lịch khám thành công. Slot khám đã được giải phóng!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy lịch khám yêu cầu.");
        }

        return "redirect:/patient/dashboard";
    }
}