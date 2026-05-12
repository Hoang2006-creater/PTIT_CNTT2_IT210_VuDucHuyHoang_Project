package com.re.project_java_web.model.dto.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpcomingAppointmentDTO {
    private Integer id;
    private LocalDate date;
    private String time;
    private String specialty;
    private String doctorName;
    private boolean canCancel;
}