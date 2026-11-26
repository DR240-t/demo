package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class GradeForm {

    @NotNull(message = "Введите оценку")
    @Min(value = 1, message = "Оценка не может быть меньше 1")
    @Max(value = 10, message = "Оценка не может быть больше 10")
    private Integer grade;

    public Integer getGrade() { return grade; }
    public void setGrade(Integer grade) { this.grade = grade; }
}
