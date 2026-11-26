package com.example.demo.service;

import com.example.demo.domain.Grade;
import com.example.demo.repository.GradeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GradeServiceTest {

    @Mock
    private GradeRepository repository;

    @InjectMocks
    private GradeService service;

    private static Grade grade(Long id, int value) {
        Grade g = new Grade();
        g.setId(id);
        g.setEnrollmentId(10L);
        g.setGrade(value);
        return g;
    }

    @Test
    @DisplayName("Список оценок берётся из репозитория")
    void getAll_returnsRepositoryData() {
        List<Grade> grades = List.of(grade(1L, 8), grade(2L, 9));
        when(repository.findAll()).thenReturn(grades);

        assertSame(grades, service.getAll());
    }

    @Test
    @DisplayName("Оценка по id найдена")
    void getById_found() {
        Grade g = grade(1L, 8);
        when(repository.findById(1L)).thenReturn(Optional.of(g));

        assertSame(g, service.getById(1L));
    }

    @Test
    @DisplayName("Оценка по id не найдена: исключение с понятным сообщением")
    void getById_missing_throws() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getById(5L));

        assertTrue(ex.getMessage().contains("5"));
    }

    @Test
    @DisplayName("Создание, обновление и удаление делегируются репозиторию")
    void createUpdateDelete_delegateToRepository() {
        Grade g = grade(1L, 8);
        when(repository.save(g)).thenReturn(g);

        assertSame(g, service.create(g));
        assertSame(g, service.update(g));
        service.delete(1L);

        verify(repository, org.mockito.Mockito.times(2)).save(g);
        verify(repository).deleteById(1L);
    }
}
