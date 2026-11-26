package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Форма курса (админ и преподаватель). */
public class CourseForm {

    @NotBlank(message = "Введите название курса")
    @Size(max = 100, message = "Название не длиннее 100 символов")
    private String title;

    @Size(max = 100, message = "Тема не длиннее 100 символов")
    private String theme;

    @Size(max = 2000, message = "Описание не длиннее 2000 символов")
    private String description;

    @NotNull(message = "Укажите дату окончания записи")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate enrollUntil;

    /** Заполняется в форме админа; у преподавателя подставляется автоматически. */
    private Long teacherId;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getEnrollUntil() { return enrollUntil; }
    public void setEnrollUntil(LocalDate enrollUntil) { this.enrollUntil = enrollUntil; }
    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
}
