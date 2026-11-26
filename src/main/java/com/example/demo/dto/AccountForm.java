package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Данные учётной записи (логин, email, пароль). */
public class AccountForm {

    @NotBlank(message = "Введите логин")
    @Size(min = 3, max = 50, message = "Логин должен быть от 3 до 50 символов")
    @Pattern(regexp = "^[A-Za-z0-9_.-]*$", message = "Логин: только латинские буквы, цифры и символы _ . -")
    private String username;

    @NotBlank(message = "Введите email")
    @Email(message = "Некорректный email")
    @Size(max = 100, message = "Email не длиннее 100 символов")
    private String email;

    @NotBlank(message = "Введите пароль")
    @Size(min = 6, max = 72, message = "Пароль должен быть от 6 до 72 символов")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
