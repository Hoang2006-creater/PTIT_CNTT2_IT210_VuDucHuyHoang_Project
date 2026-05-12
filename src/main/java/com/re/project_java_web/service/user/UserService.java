package com.re.project_java_web.service.user;

import com.re.project_java_web.exception.BusinessException;
import com.re.project_java_web.model.dto.UserProfileDTO;
import com.re.project_java_web.model.entity.User;
import com.re.project_java_web.model.entity.UserProfile;
import com.re.project_java_web.repository.UserProfileRepository;
import com.re.project_java_web.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;

    // Hàm lấy dữ liệu profile
    public UserProfileDTO getUserProfile(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy User"));

        UserProfile profile = profileRepository.findByUserId(userId)
                .orElse(new UserProfile());

        UserProfileDTO dto = new UserProfileDTO();
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole().name());

        dto.setFullName(profile.getFullName());
        dto.setPhone(profile.getPhone());
        dto.setDob(profile.getDob());
        dto.setAddress(profile.getAddress());

        return dto;
    }

    // Hàm cập nhật dữ liệu
    @Transactional
    public void updateUserProfile(Integer userId, UserProfileDTO dto) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Hồ sơ không tồn tại"));

        // Chỉ cập nhật các trường được phép
        profile.setFullName(dto.getFullName());
        profile.setPhone(dto.getPhone());
        profile.setDob(dto.getDob());
        profile.setAddress(dto.getAddress());

        profileRepository.save(profile);
    }
}