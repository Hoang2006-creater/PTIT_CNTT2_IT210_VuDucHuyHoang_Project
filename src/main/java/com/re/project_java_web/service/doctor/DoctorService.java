package com.re.project_java_web.service.doctor;

import com.re.project_java_web.model.entity.Doctor;
import com.re.project_java_web.model.entity.Specialty;
import com.re.project_java_web.repository.DoctorRepository;
import com.re.project_java_web.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final SpecialtyRepository specialtyRepository;

    // Lấy tất cả chuyên khoa từ Database
    public List<Specialty> getAllSpecialties() {
        return specialtyRepository.findAll();
    }

    // Lấy bác sĩ theo ID chuyên khoa
    public List<Doctor> getDoctorsBySpecialty(Integer specialtyId) {
        return doctorRepository.findBySpecialty_Id(specialtyId);
    }
}