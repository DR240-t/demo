package com.example.demo.service;

import com.example.demo.domain.Role;
import com.example.demo.domain.Student;
import com.example.demo.domain.User;
import com.example.demo.domain.UserRole;
import com.example.demo.dto.RegisterForm;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private StudentService studentService;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService service;

    private static RegisterForm form() {
        RegisterForm f = new RegisterForm();
        f.setUsername("  ivan ");
        f.setFirstName(" Иван ");
        f.setLastName(" Иванов ");
        f.setEmail("  Ivan@Example.COM ");
        f.setPassword("secret1");
        f.setConfirmPassword("secret1");
        return f;
    }

    private static Role role(Long id, String name) {
        Role r = new Role(name);
        r.setId(id);
        return r;
    }

    @Test
    @DisplayName("Регистрация: пароль хешируется, назначается ROLE_USER, создаётся профиль студента")
    void register_createsUserWithEncodedPasswordAndStudentProfile() {
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(role(2L, "ROLE_USER")));
        when(passwordEncoder.encode("secret1")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });

        service.register(form());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals("ivan", saved.getUsername());                 // пробелы обрезаны
        assertEquals("ivan@example.com", saved.getEmail());        // email в нижнем регистре
        assertEquals("ENCODED", saved.getPassword());              // в БД уходит хеш, а не пароль
        assertNotEquals("secret1", saved.getPassword());
        assertTrue(saved.isEnabled());
        assertTrue(saved.getRoles().stream().map(UserRole::getRoleId).anyMatch(id -> id.equals(2L)));

        verify(studentService).createProfile(42L, "Иван", "Иванов", "ivan@example.com");
    }

    @Test
    @DisplayName("Регистрация: если в БД нет роли ROLE_USER, пользователь не создаётся")
    void register_roleMissing_throws() {
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> service.register(form()));

        verify(userRepository, never()).save(any());
        verifyNoInteractions(studentService);
    }

    @Test
    @DisplayName("Создание аккаунта преподавателя: роль ROLE_TEACHER и хеш пароля")
    void createAccount_teacherRole() {
        when(roleRepository.findByName("ROLE_TEACHER")).thenReturn(Optional.of(role(3L, "ROLE_TEACHER")));
        when(passwordEncoder.encode("pass123")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User u = service.createAccount("teacher1", "T@Mail.com", "pass123", "ROLE_TEACHER");

        assertEquals("HASH", u.getPassword());
        assertEquals("t@mail.com", u.getEmail());
        assertEquals(1, u.getRoles().size());
        assertEquals(3L, u.getRoles().iterator().next().getRoleId());
    }

    @Test
    @DisplayName("Проверка занятости: логин и email нормализуются перед запросом в БД")
    void usernameAndEmailTaken_normalizeInput() {
        when(userRepository.existsByUsername("ivan")).thenReturn(true);
        when(userRepository.existsByEmail("a@b.com")).thenReturn(true);

        assertTrue(service.usernameTaken("  ivan "));
        assertTrue(service.emailTaken(" A@B.com "));
        assertFalse(service.usernameTaken("other"));
    }

    @Test
    @DisplayName("Валидация: занятые логин и email добавляют ошибки к полям формы")
    void rejectIfTaken_addsFieldErrors() {
        when(userRepository.existsByUsername("ivan")).thenReturn(true);
        when(userRepository.existsByEmail("ivan@example.com")).thenReturn(true);
        RegisterForm f = form();
        BindingResult result = new BeanPropertyBindingResult(f, "form");

        service.rejectIfTaken(f.getUsername(), f.getEmail(), result);

        assertNotNull(result.getFieldError("username"));
        assertNotNull(result.getFieldError("email"));
        assertEquals("Пользователь с таким логином уже существует", result.getFieldError("username").getDefaultMessage());
    }

    @Test
    @DisplayName("Валидация: если поле уже имеет ошибку формата, занятость не проверяется")
    void rejectIfTaken_skipsFieldsThatAlreadyHaveErrors() {
        when(userRepository.existsByEmail("ivan@example.com")).thenReturn(false);
        RegisterForm f = form();
        BindingResult result = new BeanPropertyBindingResult(f, "form");
        result.rejectValue("username", "size", "Слишком короткий логин");

        service.rejectIfTaken(f.getUsername(), f.getEmail(), result);

        verify(userRepository, never()).existsByUsername(any());
        assertEquals(1, result.getErrorCount());
    }

    @Test
    @DisplayName("Профиль студента по логину пользователя")
    void findStudentByUsername_returnsLinkedStudent() {
        User u = new User();
        u.setId(3L);
        Student s = new Student();
        s.setId(5L);
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(u));
        when(studentService.findByUserId(3L)).thenReturn(Optional.of(s));
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertEquals(Optional.of(s), service.findStudentByUsername("student1"));
        assertTrue(service.findStudentByUsername("ghost").isEmpty());
    }
}
