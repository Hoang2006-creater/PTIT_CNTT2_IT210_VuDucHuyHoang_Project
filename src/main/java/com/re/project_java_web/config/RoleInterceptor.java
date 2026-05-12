package com.re.project_java_web.config;
import com.re.project_java_web.model.entity.Role;
import com.re.project_java_web.model.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        String requestURI = request.getRequestURI();

        if (user == null) {
            response.sendRedirect("/auth/login");
            return false;
        }

        // Nếu cố tình vào trang admin mà không phải ADMIN -> Báo lỗi 403 (Cấm truy cập)
        if (requestURI.startsWith("/admin") && user.getRole() != Role.ADMIN) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang quản trị!");
            return false;
        }

        // Nếu cố tình vào trang bác sĩ mà không phải DOCTOR -> Báo lỗi 403
        if (requestURI.startsWith("/doctor") && user.getRole() != Role.DOCTOR) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Trang này chỉ dành cho Bác sĩ!");
            return false;
        }

        return true;
    }
}