package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Создание преподавателя вместе с его учётной записью. */
public class TeacherCreateForm extends AccountForm {

    @NotBlank(message = "Введите имя")
    @Size(max = 50, message = "Имя не длиннее 50 символов")
    private String firstName;

    @NotBlank(message = "Введите фамилию")
    @Size(max = 50, message = "Фамилия не длиннее 50 символов")
    private String lastName;

    @NotBlank(message = "Введите предмет")
    @Size(max = 100, message = "Предмет не длиннее 100 символов")
    private String subject;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
}
