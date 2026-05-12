package com.re.project_java_web.controller.doctor;

import com.re.project_java_web.model.entity.Appointment;
import com.re.project_java_web.model.entity.Role;
import com.re.project_java_web.model.entity.User;
import com.re.project_java_web.repository.AppointmentRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorAppointmentController {

    // Inject Repository để truy vấn dữ liệu từ Database
    private final AppointmentRepository appointmentRepository;

    @GetMapping("/appointments")
    public String showMyAppointments(HttpSession session, Model model) {

        // 1. Lấy thông tin user đang đăng nhập từ Session
        User currentDoctor = (User) session.getAttribute("user");

        // 2. Kiểm tra bảo mật: Nếu chưa đăng nhập hoặc không phải Role DOCTOR thì đuổi về trang Login
        if (currentDoctor == null || currentDoctor.getRole() != Role.DOCTOR) {
            return "redirect:/auth/login";
        }

        // 3. Gọi hàm từ Repository để lấy danh sách ca khám CỦA RIÊNG BÁC SĨ NÀY
        List<Appointment> myAppointments = appointmentRepository.findByDoctor_User_Id(currentDoctor.getId());

        model.addAttribute("appointments", myAppointments);

        // 5. Trả về file HTML (tương ứng với src/main/resources/templates/doctor/AppointmentsList.html)
        return "doctor/AppointmentsList";
    }
}