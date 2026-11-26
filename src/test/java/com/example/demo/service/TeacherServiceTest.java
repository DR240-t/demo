package com.example.demo.service;

import com.example.demo.domain.Teacher;
import com.example.demo.domain.User;
import com.example.demo.dto.AccountForm;
import com.example.demo.dto.TeacherCreateForm;
import com.example.demo.repository.TeacherRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock
    private TeacherRepository repository;
    @Mock
    private UserService userService;
    @Mock
    private UserCleaner userCleaner;

    @InjectMocks
    private TeacherService service;

    private static Teacher teacher(Long id, Long userId) {
        Teacher t = new Teacher();
        t.setId(id);
        t.setUserId(userId);
        t.setFirstName("Илья");
        t.setLastName("Волков");
        t.setSubject("Математика");
        return t;
    }

    @Test
    @DisplayName("Создание преподавателя: сначала учётная запись с ролью ROLE_TEACHER, затем профиль с привязкой")
    void createWithAccount_createsAccountAndLinksTeacher() {
        User account = new User();
        account.setId(11L);
        when(userService.createAccount("teacher1", "t@mail.com", "pass123", "ROLE_TEACHER")).thenReturn(account);
        when(repository.save(any(Teacher.class))).thenAnswer(inv -> inv.getArgument(0));
        TeacherCreateForm f = new TeacherCreateForm();
        f.setFirstName(" Илья ");
        f.setLastName(" Волков ");
        f.setSubject(" Математика ");
        f.setUsername("teacher1");
        f.setEmail("t@mail.com");
        f.setPassword("pass123");

        Teacher t = service.createWithAccount(f);

        assertEquals(11L, t.getUserId());
        assertEquals("Илья", t.getFirstName());
        assertEquals("Математика", t.getSubject());
    }

    @Test
    @DisplayName("Учётную запись преподавателю можно создать только один раз")
    void attachAccount_alreadyHasAccount_throws() {
        when(repository.findById(1L)).thenReturn(Optional.of(teacher(1L, 5L)));

        assertThrows(IllegalStateException.class, () -> service.attachAccount(1L, new AccountForm()));

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("Привязка новой учётной записи к существующему преподавателю")
    void attachAccount_linksNewAccount() {
        Teacher t = teacher(1L, null);
        User account = new User();
        account.setId(12L);
        when(repository.findById(1L)).thenReturn(Optional.of(t));
        when(userService.createAccount(anyString(), anyString(), anyString(), eq("ROLE_TEACHER"))).thenReturn(account);
        AccountForm f = new AccountForm();
        f.setUsername("teacher2");
        f.setEmail("t2@mail.com");
        f.setPassword("pass123");

        service.attachAccount(1L, f);

        assertEquals(12L, t.getUserId());
        verify(repository).save(t);
    }

    @Test
    @DisplayName("REST-обновление не теряет связь преподавателя с учётной записью")
    void update_keepsUserLink() {
        when(repository.findById(1L)).thenReturn(Optional.of(teacher(1L, 5L)));
        when(repository.save(any(Teacher.class))).thenAnswer(inv -> inv.getArgument(0));

        Teacher result = service.update(teacher(1L, null));

        assertEquals(5L, result.getUserId());
    }

    @Test
    @DisplayName("Удаление преподавателя удаляет и его учётную запись")
    void delete_removesAccount() {
        when(repository.findById(1L)).thenReturn(Optional.of(teacher(1L, 5L)));

        service.delete(1L);

        verify(repository).deleteById(1L);
        verify(userCleaner).deleteUser(5L);
    }
}
