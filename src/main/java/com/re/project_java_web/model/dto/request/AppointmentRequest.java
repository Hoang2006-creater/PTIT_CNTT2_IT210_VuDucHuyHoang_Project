package com.re.project_java_web.model.dto.request;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class AppointmentRequest {

    @NotBlank(message = "Vui lòng chọn chuyên khoa!")
    private String specialty;

    @NotNull(message = "Vui lòng chọn bác sĩ khám!")
    private Integer doctorId;

    @NotNull(message = "Vui lòng chọn ngày khám!")
    @FutureOrPresent(message = "Ngày khám không hợp lệ (Không được chọn ngày trong quá khứ)!")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @NotBlank(message = "Vui lòng chọn giờ hẹn!")
    private String time;

    private String note;
}