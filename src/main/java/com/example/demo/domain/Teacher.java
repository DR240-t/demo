package com.example.demo.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("teachers")
public class Teacher {
    @Id
    private Long id;

    @NotBlank(message = "Введите имя")
    @Size(max = 50, message = "Имя не длиннее 50 символов")
    private String firstName;

    @NotBlank(message = "Введите фамилию")
    @Size(max = 50, message = "Фамилия не длиннее 50 символов")
    private String lastName;

    @NotBlank(message = "Введите предмет")
    @Size(max = 100, message = "Предмет не длиннее 100 символов")
    private String subject;

    /** Учётная запись преподавателя (роль ROLE_TEACHER). */
    private Long userId;

    public Teacher() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
