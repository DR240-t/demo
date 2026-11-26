package com.example.demo.service;

import com.example.demo.domain.Student;
import com.example.demo.repository.StudentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;
    @Mock
    private UserCleaner userCleaner;

    @InjectMocks
    private StudentService service;

    private static Student student(Long id, Long userId, String email) {
        Student s = new Student();
        s.setId(id);
        s.setUserId(userId);
        s.setEmail(email);
        s.setFirstName("Имя");
        s.setLastName("Фамилия");
        return s;
    }

    @Test
    @DisplayName("Профиль: если админ раньше завёл студента с таким email, он привязывается к новой учётной записи")
    void createProfile_linksExistingStudentByEmail() {
        Student existing = student(5L, null, "a@b.com");
        when(repository.findByEmail("a@b.com")).thenReturn(Optional.of(existing));
        when(repository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = service.createProfile(42L, "Иван", "Иванов", "a@b.com");

        assertEquals(5L, result.getId());
        assertEquals(42L, result.getUserId());
    }

    @Test
    @DisplayName("Профиль: студент с таким email уже привязан к другой учётной записи")
    void createProfile_emailBelongsToOtherAccount_throws() {
        when(repository.findByEmail("a@b.com")).thenReturn(Optional.of(student(5L, 9L, "a@b.com")));

        assertThrows(IllegalStateException.class, () -> service.createProfile(42L, "Иван", "Иванов", "a@b.com"));

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Профиль: нового студента создаёт с данными регистрации")
    void createProfile_createsNewStudent() {
        when(repository.findByEmail("a@b.com")).thenReturn(Optional.empty());
        when(repository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = service.createProfile(42L, "Иван", "Иванов", "a@b.com");

        assertEquals("Иван", result.getFirstName());
        assertEquals("Иванов", result.getLastName());
        assertEquals("a@b.com", result.getEmail());
        assertEquals(42L, result.getUserId());
    }

    @Test
    @DisplayName("Email занят другим студентом: свой email не считается занятым")
    void emailTakenByOther() {
        when(repository.findByEmail("mine@b.com")).thenReturn(Optional.of(student(5L, null, "mine@b.com")));
        when(repository.findByEmail("other@b.com")).thenReturn(Optional.of(student(6L, null, "other@b.com")));
        when(repository.findByEmail("free@b.com")).thenReturn(Optional.empty());

        assertFalse(service.emailTakenByOther("mine@b.com", 5L));
        assertTrue(service.emailTakenByOther("other@b.com", 5L));
        assertFalse(service.emailTakenByOther("free@b.com", 5L));
    }

    @Test
    @DisplayName("REST-обновление не теряет связь студента с учётной записью")
    void update_keepsUserLink() {
        when(repository.findById(5L)).thenReturn(Optional.of(student(5L, 9L, "a@b.com")));
        when(repository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        Student result = service.update(student(5L, null, "new@b.com"));

        assertEquals(9L, result.getUserId());
        assertEquals("new@b.com", result.getEmail());
    }

    @Test
    @DisplayName("Редактирование из формы: данные обрезаются от лишних пробелов")
    void updateDetails_trimsValues() {
        Student stored = student(5L, 9L, "old@b.com");
        when(repository.findById(5L)).thenReturn(Optional.of(stored));
        when(repository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));
        Student form = student(null, null, "  new@b.com ");
        form.setFirstName("  Пётр ");
        form.setLastName(" Петров  ");

        Student result = service.updateDetails(5L, form);

        assertEquals("Пётр", result.getFirstName());
        assertEquals("Петров", result.getLastName());
        assertEquals("new@b.com", result.getEmail());
        assertEquals(9L, result.getUserId());
    }

    @Test
    @DisplayName("Удаление студента удаляет и его учётную запись")
    void delete_removesLinkedAccount() {
        when(repository.findById(5L)).thenReturn(Optional.of(student(5L, 9L, "a@b.com")));

        service.delete(5L);

        verify(repository).deleteById(5L);
        verify(userCleaner).deleteUser(9L);
    }

    @Test
    @DisplayName("Удаление студента без учётной записи не трогает пользователей")
    void delete_withoutAccount_doesNotTouchUsers() {
        when(repository.findById(5L)).thenReturn(Optional.of(student(5L, null, "a@b.com")));

        service.delete(5L);

        verify(repository).deleteById(5L);
        verifyNoInteractions(userCleaner);
    }
}
