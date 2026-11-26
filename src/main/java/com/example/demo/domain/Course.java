package com.example.demo.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("courses")
public class Course {
    @Id
    private Long id;

    @NotBlank(message = "Введите название курса")
    @Size(max = 100, message = "Название не длиннее 100 символов")
    private String title;

    @NotNull(message = "Выберите преподавателя")
    private Long teacherId;

    @Size(max = 2000, message = "Описание не длиннее 2000 символов")
    private String description;

    @Size(max = 100, message = "Тема не длиннее 100 символов")
    private String theme;

    /** Последний день записи на курс (null = без ограничения). */
    private java.time.LocalDate enrollUntil;

    public Course() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public java.time.LocalDate getEnrollUntil() { return enrollUntil; }
    public void setEnrollUntil(java.time.LocalDate enrollUntil) { this.enrollUntil = enrollUntil; }
}
