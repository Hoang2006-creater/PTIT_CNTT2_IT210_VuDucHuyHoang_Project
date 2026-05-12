package com.re.project_java_web.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "medicines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Medicine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "Tên thuốc không được để trống!")
    private String name;

    @NotNull(message = "Số lượng không được để trống!")
    @Min(value = 0, message = "Số lượng không được nhập số âm!")
    private Integer stock;

    @NotNull(message = "Giá tiền không được để trống!")
    @Min(value = 0, message = "Giá tiền không được nhập số âm!")
    private Double price;
}