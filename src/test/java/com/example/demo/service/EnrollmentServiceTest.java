package com.example.demo.service;

import com.example.demo.domain.Course;
import com.example.demo.domain.Enrollment;
import com.example.demo.domain.Grade;
import com.example.demo.domain.Student;
import com.example.demo.dto.EnrollmentRow;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.GradeRepository;
import com.example.demo.repository.StudentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Unit-тесты бизнес-логики записи на курсы и оценок. Репозитории замоканы, БД не нужна. */
@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private GradeRepository gradeRepository;

    @InjectMocks
    private EnrollmentService service;

    // ------------------------------------------------------------ вспомогательные фабрики

    private static Course course(Long id, String theme, LocalDate enrollUntil) {
        Course c = new Course();
        c.setId(id);
        c.setTitle("Курс " + id);
        c.setTheme(theme);
        c.setEnrollUntil(enrollUntil);
        return c;
    }

    private static Enrollment enrollment(Long id, Long studentId, Long courseId, String status) {
        Enrollment e = new Enrollment();
        e.setId(id);
        e.setStudentId(studentId);
        e.setCourseId(courseId);
        e.setStatus(status);
        return e;
    }

    // ------------------------------------------------------------ запись на курс

    @Test
    @DisplayName("Запись: создаётся запись со статусом active и сегодняшней датой")
    void enrollStudent_createsActiveEnrollment() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(new Student()));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course(2L, null, LocalDate.now().plusDays(5))));
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of());
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));

        Enrollment result = service.enrollStudent(1L, 2L);

        assertEquals(1L, result.getStudentId());
        assertEquals(2L, result.getCourseId());
        assertEquals("active", result.getStatus());
        assertEquals(LocalDate.now(), result.getEnrollDate());
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    @DisplayName("Запись: курс без ограничения даты и курс, у которого последний день записи сегодня, открыты")
    void enrollStudent_allowedWhenNoDeadlineOrDeadlineIsToday() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(new Student()));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course(2L, null, null)));
        when(courseRepository.findById(3L)).thenReturn(Optional.of(course(3L, null, LocalDate.now())));
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of());
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> inv.getArgument(0));

        assertDoesNotThrow(() -> service.enrollStudent(1L, 2L));
        assertDoesNotThrow(() -> service.enrollStudent(1L, 3L));
    }

    @Test
    @DisplayName("Запись: на курс с прошедшей датой окончания записи нельзя")
    void enrollStudent_closedCourse_throws() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(new Student()));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course(2L, null, LocalDate.now().minusDays(1))));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.enrollStudent(1L, 2L));

        assertTrue(ex.getMessage().contains("закрыта"));
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Запись: повторная запись на тот же курс запрещена")
    void enrollStudent_duplicate_throws() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(new Student()));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course(2L, null, null)));
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of(enrollment(10L, 1L, 2L, "active")));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.enrollStudent(1L, 2L));

        assertTrue(ex.getMessage().contains("уже записан"));
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Запись: несуществующий студент, дальше проверки не идут")
    void enrollStudent_studentNotFound_throws() {
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.enrollStudent(1L, 2L));

        verifyNoInteractions(courseRepository);
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Запись: несуществующий курс")
    void enrollStudent_courseNotFound_throws() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(new Student()));
        when(courseRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.enrollStudent(1L, 2L));

        verify(enrollmentRepository, never()).save(any());
    }

    // ------------------------------------------------------------ рекомендации

    @Test
    @DisplayName("Рекомендации: та же тема, без текущего курса, без уже выбранных и без закрытых")
    void getRecommendations_filtersCourses() {
        Course main = course(2L, "Math", LocalDate.now().plusDays(5));
        Course open = course(3L, "Math", null);
        Course closed = course(4L, "Math", LocalDate.now().minusDays(1));
        Course alreadyTaken = course(5L, "Math", LocalDate.now().plusDays(5));

        when(courseRepository.findById(2L)).thenReturn(Optional.of(main));
        when(courseRepository.findByTheme("Math")).thenReturn(List.of(main, open, closed, alreadyTaken));
        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of(enrollment(100L, 1L, 5L, "active")));

        List<Course> result = service.getRecommendations(1L, 2L);

        assertEquals(List.of(open), result);
    }

    @Test
    @DisplayName("Рекомендации: у курса нет темы, список пуст и поиск по теме не выполняется")
    void getRecommendations_noTheme_returnsEmpty() {
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course(2L, null, null)));

        assertTrue(service.getRecommendations(1L, 2L).isEmpty());

        verify(courseRepository, never()).findByTheme(any());
    }

    // ------------------------------------------------------------ оценка преподавателем

    @Test
    @DisplayName("Оценка: запись переходит в passed, оценка попадает в архив с сегодняшней датой")
    void gradeByTeacher_savesGradeAndClosesEnrollment() {
        Enrollment e = enrollment(10L, 1L, 2L, "active");
        Course c = course(2L, null, null);
        c.setTeacherId(7L);
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(e));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(c));

        service.gradeByTeacher(7L, 10L, 9);

        ArgumentCaptor<Grade> captor = ArgumentCaptor.forClass(Grade.class);
        verify(gradeRepository).save(captor.capture());
        assertEquals(10L, captor.getValue().getEnrollmentId());
        assertEquals(9, captor.getValue().getGrade());
        assertEquals(LocalDate.now(), captor.getValue().getFinishDate());

        assertEquals("passed", e.getStatus());
        verify(enrollmentRepository).save(e);
    }

    @Test
    @DisplayName("Оценка: преподаватель не может оценивать чужой курс")
    void gradeByTeacher_otherTeacher_throwsAccessDenied() {
        Enrollment e = enrollment(10L, 1L, 2L, "active");
        Course c = course(2L, null, null);
        c.setTeacherId(7L);
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(e));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(c));

        assertThrows(AccessDeniedException.class, () -> service.gradeByTeacher(99L, 10L, 9));

        verify(gradeRepository, never()).save(any());
        assertEquals("active", e.getStatus());
    }

    @Test
    @DisplayName("Оценка: нельзя поставить повторно")
    void gradeByTeacher_alreadyPassed_throws() {
        Enrollment e = enrollment(10L, 1L, 2L, "passed");
        Course c = course(2L, null, null);
        c.setTeacherId(7L);
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(e));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(c));

        assertThrows(IllegalStateException.class, () -> service.gradeByTeacher(7L, 10L, 9));

        verify(gradeRepository, never()).save(any());
    }

    @ParameterizedTest(name = "оценка {0} недопустима")
    @ValueSource(ints = {-5, 0, 11, 100})
    @DisplayName("Оценка: значение вне диапазона 1..10 отклоняется")
    void gradeByTeacher_valueOutOfRange_throws(int value) {
        Enrollment e = enrollment(10L, 1L, 2L, "active");
        Course c = course(2L, null, null);
        c.setTeacherId(7L);
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(e));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(c));

        assertThrows(IllegalArgumentException.class, () -> service.gradeByTeacher(7L, 10L, value));

        verify(gradeRepository, never()).save(any());
        assertEquals("active", e.getStatus());
    }

    // ------------------------------------------------------------ правка записи админом

    @Test
    @DisplayName("Админ: статус passed без оценки не принимается")
    void adminUpdate_passedWithoutGrade_throws() {
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(enrollment(10L, 1L, 2L, "active")));
        when(gradeRepository.findByEnrollmentId(10L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.adminUpdate(10L, "passed", null));

        verify(gradeRepository, never()).save(any());
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("Админ: passed с оценкой создаёт оценку в архиве")
    void adminUpdate_passedCreatesGrade() {
        Enrollment e = enrollment(10L, 1L, 2L, "active");
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(e));
        when(gradeRepository.findByEnrollmentId(10L)).thenReturn(Optional.empty());

        service.adminUpdate(10L, "passed", 7);

        ArgumentCaptor<Grade> captor = ArgumentCaptor.forClass(Grade.class);
        verify(gradeRepository).save(captor.capture());
        assertEquals(7, captor.getValue().getGrade());
        assertEquals(10L, captor.getValue().getEnrollmentId());
        assertNotNull(captor.getValue().getFinishDate());
        assertEquals("passed", e.getStatus());
        verify(enrollmentRepository).save(e);
    }

    @Test
    @DisplayName("Админ: возврат в active удаляет оценку из архива")
    void adminUpdate_activeDeletesGrade() {
        Enrollment e = enrollment(10L, 1L, 2L, "passed");
        Grade g = new Grade();
        g.setId(3L);
        g.setEnrollmentId(10L);
        g.setGrade(8);
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(e));
        when(gradeRepository.findByEnrollmentId(10L)).thenReturn(Optional.of(g));

        service.adminUpdate(10L, "active", null);

        verify(gradeRepository).deleteById(3L);
        assertEquals("active", e.getStatus());
    }

    @Test
    @DisplayName("Админ: неизвестный статус отклоняется")
    void adminUpdate_unknownStatus_throws() {
        when(enrollmentRepository.findById(10L)).thenReturn(Optional.of(enrollment(10L, 1L, 2L, "active")));
        when(gradeRepository.findByEnrollmentId(10L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.adminUpdate(10L, "cancelled", null));
    }

    // ------------------------------------------------------------ строки для отображения

    @Test
    @DisplayName("Строки кабинета: имя студента, название курса и оценка из архива собираются вместе")
    void rowsForStudent_joinsStudentCourseAndGrade() {
        Student s = new Student();
        s.setId(5L);
        s.setFirstName("Иван");
        s.setLastName("Иванов");
        Course c = course(2L, null, null);
        c.setTitle("Математика");
        Enrollment e = enrollment(1L, 5L, 2L, "passed");
        e.setEnrollDate(LocalDate.of(2026, 10, 1));
        Grade g = new Grade();
        g.setEnrollmentId(1L);
        g.setGrade(8);
        g.setFinishDate(LocalDate.of(2026, 11, 1));

        when(enrollmentRepository.findByStudentId(5L)).thenReturn(List.of(e));
        when(studentRepository.findAll()).thenReturn(List.of(s));
        when(courseRepository.findAll()).thenReturn(List.of(c));
        when(gradeRepository.findAll()).thenReturn(List.of(g));

        List<EnrollmentRow> rows = service.rowsForStudent(5L);

        assertEquals(1, rows.size());
        EnrollmentRow r = rows.get(0);
        assertEquals("Иванов Иван", r.getStudentName());
        assertEquals("Математика", r.getCourseTitle());
        assertEquals("passed", r.getStatus());
        assertEquals(8, r.getGrade());
        assertEquals(LocalDate.of(2026, 11, 1), r.getFinishDate());
    }
}
