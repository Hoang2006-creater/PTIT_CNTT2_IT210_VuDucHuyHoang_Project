package com.re.project_java_web.model.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ExaminationRequest {
    private Integer appointmentId;

    @NotBlank(message = "Vui lòng nhập kết luận chẩn đoán bệnh!")
    private String diagnosis;

    @Valid
    private List<PrescriptionItem> medicines;

    @Data
    public static class PrescriptionItem {
        @NotNull(message = "Vui lòng chọn loại thuốc!")
        @Min(value = 1, message = "Mã thuốc không hợp lệ!")
        private Integer medicineId;

        @NotNull(message = "Vui lòng nhập số lượng thuốc!")
        @Min(value = 1, message = "Số lượng thuốc phải lớn hơn 0!")
        private Integer quantity;
    }
}