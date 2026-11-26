package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Редактирование записи администратором: статус и оценка. */
public class EnrollmentEditForm {

    @NotBlank(message = "Выберите статус")
    private String status;

    @Min(value = 1, message = "Оценка не может быть меньше 1")
    @Max(value = 10, message = "Оценка не может быть больше 10")
    private Integer grade;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getGrade() { return grade; }
    public void setGrade(Integer grade) { this.grade = grade; }
}
