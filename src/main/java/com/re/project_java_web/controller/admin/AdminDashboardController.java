package com.re.project_java_web.controller.admin;

import com.re.project_java_web.model.dto.Response.MonthlyRevenueDTO;
import com.re.project_java_web.model.dto.Response.TopDoctorDTO;
import com.re.project_java_web.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tools.jackson.databind.ObjectMapper;

import java.time.Year;
import java.util.List;

@Controller
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AppointmentRepository appointmentRepository;
    // Dùng để ép kiểu sang JSON
    private final ObjectMapper objectMapper = new ObjectMapper();

    @GetMapping
    public String showDashboard(Model model) {
        try {
            // 1. Lấy Top 5 Bác sĩ (Dùng PageRequest để thay thế hàm LIMIT trong SQL)
            List<TopDoctorDTO> topDoctors = appointmentRepository.getTopDoctors(PageRequest.of(0, 5));

            // 2. Lấy Doanh thu theo tháng của năm hiện tại
            int currentYear = Year.now().getValue();
            List<MonthlyRevenueDTO> monthlyRevenues = appointmentRepository.getMonthlyRevenue(currentYear);

            // 3. Chuyển List thành chuỗi JSON để ném vào mã JavaScript của thẻ HTML
            model.addAttribute("topDoctorsJson", objectMapper.writeValueAsString(topDoctors));
            model.addAttribute("monthlyRevenuesJson", objectMapper.writeValueAsString(monthlyRevenues));
            model.addAttribute("currentYear", currentYear);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return "admin/AdminDashboard";
    }
}