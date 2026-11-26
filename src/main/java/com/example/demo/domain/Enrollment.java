package com.example.demo.domain;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDate;

@Table("enrollments")
public class Enrollment {
    @Id
    private Long id;
    @NotNull(message = "Укажите студента (studentId)")
    private Long studentId;

    @NotNull(message = "Укажите курс (courseId)")
    private Long courseId;

    private LocalDate enrollDate;

    @Pattern(regexp = "active|passed", message = "Статус: active или passed")
    private String status;

    public Enrollment(){}

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getCourseId() {
        return courseId;
    }
    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public LocalDate getEnrollDate() {
        return enrollDate;
    }
    public void setEnrollDate(LocalDate enrollDate) {
        this.enrollDate = enrollDate;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}
