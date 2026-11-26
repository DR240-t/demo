package com.example.demo.domain;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("students")
public class Student {
    @Id
    private Long id;

    @NotBlank(message = "Введите имя")
    @Size(max = 50, message = "Имя не длиннее 50 символов")
    private String firstName;

    @NotBlank(message = "Введите фамилию")
    @Size(max = 50, message = "Фамилия не длиннее 50 символов")
    private String lastName;

    @NotBlank(message = "Введите email")
    @Email(message = "Некорректный email")
    @Size(max = 100, message = "Email не длиннее 100 символов")
    private String email;

    /** Учётная запись, к которой привязан студент (может быть null у студентов, созданных админом). */
    private Long userId;

    public Student() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
