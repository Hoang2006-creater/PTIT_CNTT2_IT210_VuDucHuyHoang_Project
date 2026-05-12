package com.re.project_java_web.model.dto.Response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class MedicalRecordDTO {
    private Integer appointmentId;
    private LocalDate date;
    private String time;
    private String doctorName;
    private String specialty;
    private String diagnosis;
    private String note;
    private List<PrescriptionItemDTO> medicines;

    // Tạo một class nhỏ ở bên trong để chứa thông tin từng loại thuốc
    @Data
    @Builder
    public static class PrescriptionItemDTO {
        private String name;
        private Integer quantity;
    }
}