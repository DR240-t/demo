package com.example.demo.service;

import com.example.demo.domain.Course;
import com.example.demo.dto.CourseForm;
import com.example.demo.repository.CourseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository repository;

    @InjectMocks
    private CourseService service;

    private static Course course(Long id, Long teacherId) {
        Course c = new Course();
        c.setId(id);
        c.setTeacherId(teacherId);
        return c;
    }

    @Test
    @DisplayName("Преподаватель получает свой курс")
    void getOwned_owner_returnsCourse() {
        Course c = course(1L, 7L);
        when(repository.findById(1L)).thenReturn(Optional.of(c));

        assertSame(c, service.getOwned(1L, 7L));
    }

    @Test
    @DisplayName("Чужой курс и курс без преподавателя недоступны: AccessDenied (403)")
    void getOwned_notOwner_throwsAccessDenied() {
        when(repository.findById(1L)).thenReturn(Optional.of(course(1L, 7L)));
        when(repository.findById(2L)).thenReturn(Optional.of(course(2L, null)));

        assertThrows(AccessDeniedException.class, () -> service.getOwned(1L, 99L));
        assertThrows(AccessDeniedException.class, () -> service.getOwned(2L, 7L));
    }

    @Test
    @DisplayName("Несуществующий курс")
    void getById_missing_throws() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getById(5L));
    }

    @Test
    @DisplayName("Создание из формы: пробелы обрезаются, пустые тема и описание становятся null, назначается преподаватель")
    void createFromForm_trimsAndSetsTeacher() {
        when(repository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));
        CourseForm f = new CourseForm();
        f.setTitle("  Алгебра ");
        f.setTheme("   ");
        f.setDescription("");
        f.setEnrollUntil(LocalDate.now().plusDays(10));

        Course c = service.createFromForm(f, 7L);

        assertEquals("Алгебра", c.getTitle());
        assertNull(c.getTheme());
        assertNull(c.getDescription());
        assertEquals(7L, c.getTeacherId());
        assertEquals(LocalDate.now().plusDays(10), c.getEnrollUntil());
    }

    @Test
    @DisplayName("Редактирование из формы меняет поля существующего курса и преподавателя")
    void updateFromForm_changesFields() {
        Course stored = course(1L, 7L);
        stored.setTitle("Старое");
        when(repository.findById(1L)).thenReturn(Optional.of(stored));
        when(repository.save(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));
        CourseForm f = new CourseForm();
        f.setTitle("Новое");
        f.setTheme("Тема");
        f.setDescription("Описание");
        f.setEnrollUntil(LocalDate.now().plusDays(3));
        f.setTeacherId(8L);

        Course c = service.updateFromForm(1L, f);

        assertEquals(1L, c.getId());
        assertEquals("Новое", c.getTitle());
        assertEquals("Тема", c.getTheme());
        assertEquals(8L, c.getTeacherId());
    }
}
