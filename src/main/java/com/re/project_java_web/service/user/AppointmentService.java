package com.re.project_java_web.service.user;

import com.re.project_java_web.model.dto.request.AppointmentRequest;
import com.re.project_java_web.model.entity.Appointment;
import com.re.project_java_web.model.entity.Doctor;
import com.re.project_java_web.model.entity.User;
import com.re.project_java_web.repository.AppointmentRepository;
import com.re.project_java_web.repository.DoctorRepository;
import com.re.project_java_web.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;

    @Transactional
    public void bookAppointment(AppointmentRequest request, Integer patientId) {

        String startTimeStr = request.getTime().substring(0, 5);
        java.time.LocalTime startTime = java.time.LocalTime.parse(startTimeStr);

        LocalDateTime appointmentDateTime = LocalDateTime.of(request.getDate(), startTime);

        boolean isConflict = appointmentRepository.existsByDoctor_UserIdAndAppointmentTimeAndStatusNot(
                request.getDoctorId(),
                appointmentDateTime,
                "CANCELLED"
        );

        if (isConflict) {
            throw new IllegalStateException("Bác sĩ đã có lịch hẹn vào khung giờ này!");
        }

        User patient = userRepository.findById(patientId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bệnh nhân"));
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bác sĩ"));


        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentTime(appointmentDateTime);
        appointment.setNote(request.getNote());
        appointment.setStatus("PENDING");

        appointmentRepository.save(appointment);
    }
}