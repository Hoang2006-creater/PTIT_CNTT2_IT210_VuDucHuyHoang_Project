package com.re.project_java_web.controller.user;

import com.re.project_java_web.exception.BusinessException;
import com.re.project_java_web.model.dto.UserProfileDTO;
import com.re.project_java_web.model.entity.User;

import com.re.project_java_web.service.user.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    @GetMapping
    public String showProfile(HttpSession session, Model model) {
        // Kiểm tra xem đã đăng nhập chưa
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        // Lấy dữ liệu profile từ Database lên
        UserProfileDTO profileDto = userService.getUserProfile(user.getId());
        model.addAttribute("profileDto", profileDto);

        return "Profile";
    }

    // xử lý khi bấm nút thay đổi
    @PostMapping("/update")
    public String updateProfile(@Valid @ModelAttribute("profileDto") UserProfileDTO dto,
                                BindingResult bindingResult,
                                HttpSession session,
                                RedirectAttributes ra) {

        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/auth/login";

        if (bindingResult.hasErrors()) {
            return "Profile";
        }

        try {
            // Gọi Service để update xuống Database
            userService.updateUserProfile(user.getId(), dto);
            ra.addFlashAttribute("message", "Cập nhật hồ sơ thành công!");
            return "redirect:/profile";
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/profile";
        }
    }
}