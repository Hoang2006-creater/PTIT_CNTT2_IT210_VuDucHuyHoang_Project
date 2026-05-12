package com.re.project_java_web.service.user;

import com.re.project_java_web.exception.BusinessException;
import com.re.project_java_web.model.dto.request.LoginRequest;
import com.re.project_java_web.model.dto.request.RegisterRequest;
import com.re.project_java_web.model.entity.Role;
import com.re.project_java_web.model.entity.User;
import com.re.project_java_web.model.entity.UserProfile;
import com.re.project_java_web.repository.UserProfileRepository;
import com.re.project_java_web.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    @Transactional
    public void register(RegisterRequest registerRequest) {
        // Check trùng userName
        if(userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new BusinessException("Tên tài khoản đã tồn tại!");
        }
        // Tạo entity user
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole(Role.valueOf(registerRequest.getRole().toUpperCase()));
        userRepository.save(user);

        //Tạo Profile trống
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setFullName(registerRequest.getFullName());
        userProfileRepository.save(profile);
    }

    public User login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("Tài khoản không tồn tại"));

        // Kiểm tra mật khẩu đã băm
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("Mật khẩu không chính xác");
        }

        return user;
    }
}