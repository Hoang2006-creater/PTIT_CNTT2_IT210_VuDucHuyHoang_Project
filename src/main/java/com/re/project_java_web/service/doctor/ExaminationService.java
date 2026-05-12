package com.re.project_java_web.service.doctor;


import com.re.project_java_web.model.dto.request.ExaminationRequest;
import com.re.project_java_web.model.entity.*;
import com.re.project_java_web.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExaminationService {

    private final AppointmentRepository appointmentRepo;
    private final MedicalRecordRepository medicalRecordRepo;
    private final PrescriptionRepository prescriptionRepo;
    private final PrescriptionDetailRepository prescriptionDetailRepo;
    private final MedicineRepository medicineRepo;
    @Transactional(rollbackFor = Exception.class)
    public void processExamination(ExaminationRequest request) {

        // BƯỚC 1: Lấy và cập nhật Lịch khám
        Appointment appointment = appointmentRepo.findById(request.getAppointmentId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ca khám!"));
        appointment.setStatus("DONE");
        appointmentRepo.save(appointment);

        // B Tạo Hồ sơ bệnh án
        MedicalRecord record = new MedicalRecord();
        record.setAppointment(appointment);
        record.setDiagnosis(request.getDiagnosis());
        MedicalRecord savedRecord = medicalRecordRepo.save(record);

        // BƯỚC 3 & 4: Xử lý Đơn thuốc
        if (request.getMedicines() != null && !request.getMedicines().isEmpty()) {

            // 3. Tạo Đơn thuốc
            Prescription prescription = new Prescription();
            prescription.setMedicalRecord(savedRecord);
            prescription.setStatus("PENDING");
            Prescription savedPrescription = prescriptionRepo.save(prescription);

            // 4. Lưu từng chi tiết thuốc và kiểm tra Tồn kho
            for (ExaminationRequest.PrescriptionItem item :request.getMedicines()) {
                Medicine medicine = medicineRepo.findById(item.getMedicineId())
                        .orElseThrow(() -> new IllegalArgumentException("Mã thuốc không hợp lệ!"));

                // KỊCH BẢN ROLLBACK: Trùng/Hết thuốc
                if (medicine.getStock() < item.getQuantity()) {
                    throw new IllegalStateException("Thuốc " + medicine.getName() + " không đủ số lượng trong kho!");
                }

                // Cập nhật tồn kho tạm thời
                medicine.setStock(medicine.getStock() - item.getQuantity());
                medicineRepo.save(medicine);

                // Lưu chi tiết đơn thuốc
                PrescriptionDetail detail = new PrescriptionDetail();
                detail.setPrescription(savedPrescription);
                detail.setMedicine(medicine);
                detail.setQuantity(item.getQuantity());

                prescriptionDetailRepo.save(detail);
            }
        }
    }
}