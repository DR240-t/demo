package com.example.demo.service;

import com.example.demo.domain.Role;
import com.example.demo.domain.Student;
import com.example.demo.domain.User;
import com.example.demo.domain.UserRole;
import com.example.demo.dto.RegisterForm;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;

import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentService studentService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       StudentService studentService,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.studentService = studentService;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean usernameTaken(String username) {
        return userRepository.existsByUsername(username.trim());
    }

    public boolean emailTaken(String email) {
        return userRepository.existsByEmail(normalizeEmail(email));
    }

    /** Добавляет в BindingResult ошибки "логин/email уже заняты" (если поля сами по себе корректны). */
    public void rejectIfTaken(String username, String email, BindingResult result) {
        if (!result.hasFieldErrors("username") && username != null && usernameTaken(username)) {
            result.rejectValue("username", "taken", "Пользователь с таким логином уже существует");
        }
        if (!result.hasFieldErrors("email") && email != null && emailTaken(email)) {
            result.rejectValue("email", "taken", "Пользователь с таким email уже существует");
        }
    }

    /** Создаёт учётную запись с паролем в BCrypt и указанной ролью (ROLE_USER / ROLE_TEACHER / ROLE_ADMIN). */
    @Transactional
    public User createAccount(String username, String email, String rawPassword, String roleName) {
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("В таблице roles нет роли " + roleName));

        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setEmail(normalizeEmail(email));
        user.setEnabled(true);
        user.getRoles().add(new UserRole(role.getId()));
        return userRepository.save(user);
    }

    /** Регистрация: учётная запись с ролью ROLE_USER + профиль студента, привязанный к ней. */
    @Transactional
    public void register(RegisterForm form) {
        User saved = createAccount(form.getUsername(), form.getEmail(), form.getPassword(), "ROLE_USER");
        studentService.createProfile(saved.getId(),
                form.getFirstName().trim(),
                form.getLastName().trim(),
                saved.getEmail());
    }

    public void deleteUser(Long userId) {
        if (userId != null && userRepository.existsById(userId)) {
            userRepository.deleteById(userId);
        }
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /** Студент, привязанный к текущему пользователю (по логину). */
    public Optional<Student> findStudentByUsername(String username) {
        return userRepository.findByUsername(username)
                .flatMap(u -> studentService.findByUserId(u.getId()));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
