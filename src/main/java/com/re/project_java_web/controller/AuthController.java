package com.re.project_java_web.controller;

import com.re.project_java_web.exception.BusinessException;
import com.re.project_java_web.model.dto.request.LoginRequest;
import com.re.project_java_web.model.dto.request.RegisterRequest;
import com.re.project_java_web.model.entity.Role;
import com.re.project_java_web.model.entity.User;
import com.re.project_java_web.service.user.AuthService;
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
@RequestMapping("/auth")
@RequiredArgsConstructor
@Valid
public class AuthController {

    private final AuthService authService;
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "Register";
    }
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("loginRequest", new LoginRequest());
        return "Login";
    }

    @PostMapping("/register")
    public String handleRegister(@Valid @ModelAttribute("registerRequest") RegisterRequest request, BindingResult bindingResult, RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            return "Register";
        }
        try {
            authService.register(request);
            ra.addFlashAttribute("message", "Đăng ký thành công! Vui lòng đăng nhập.");
            return "redirect:/auth/login";
        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/register";
        }
    }

    @PostMapping("/login")
    public String handleLogin(@Valid @ModelAttribute("loginRequest") LoginRequest request,BindingResult bindingResult, HttpSession session, RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            return "Login";
        }
        try {
            User user = authService.login(request);
            session.setAttribute("user", user);

            if (user.getRole() == Role.ADMIN) {
                return "redirect:/admin/dashboard";
            }

            if (user.getRole() == Role.DOCTOR){
                return "redirect:/doctor/appointments";
            }
            return "redirect:/patient/dashboard";

        } catch (BusinessException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/login";
        }
    }
}