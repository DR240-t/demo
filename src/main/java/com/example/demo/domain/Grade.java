package com.example.demo.domain;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import java.time.LocalDate;

@Table("grades")
public class Grade {
    @Id
    private Long id;
    @NotNull(message = "Укажите запись (enrollmentId)")
    private Long enrollmentId;

    @NotNull(message = "Укажите оценку")
    @Min(value = 1, message = "Оценка не может быть меньше 1")
    @Max(value = 10, message = "Оценка не может быть больше 10")
    private Integer grade;

    private LocalDate finishDate;

    public Grade(){}

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Long getEnrollmentId() {
        return enrollmentId;
    }
    public void setEnrollmentId(Long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public Integer getGrade() {
        return grade;
    }
    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    public LocalDate getFinishDate() {
        return finishDate;
    }
    public void setFinishDate(LocalDate finishDate) {
        this.finishDate = finishDate;
    }
}
