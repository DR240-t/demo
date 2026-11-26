package com.example.demo.web;

import com.example.demo.domain.Course;
import com.example.demo.domain.Enrollment;
import com.example.demo.domain.Teacher;
import com.example.demo.dto.CourseForm;
import com.example.demo.dto.RegisterForm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Серверная валидация: невалидные данные возвращают форму с ошибками, бизнес-логика не вызывается. */
class ValidationMvcTest extends AbstractMvcTest {

    // ------------------------------------------------------------ регистрация

    @Test
    @DisplayName("Регистрация: короткий логин, неверный email и короткий пароль дают ошибки у полей")
    void register_invalidData_returnsFormWithErrors() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "ab")
                        .param("firstName", "Тест")
                        .param("lastName", "Тестов")
                        .param("email", "bad-email")
                        .param("password", "123")
                        .param("confirmPassword", "123"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(hasErrorsFor("username", "email", "password"));

        verify(userService, never()).register(any());
    }

    @Test
    @DisplayName("Регистрация: пустая форма даёт ошибки обязательных полей")
    void register_emptyForm_returnsErrors() throws Exception {
        mockMvc.perform(post("/register").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(hasErrorsFor("username", "firstName", "lastName", "email", "password", "confirmPassword"));

        verify(userService, never()).register(any());
    }

    @Test
    @DisplayName("Регистрация: пароли не совпадают")
    void register_passwordMismatch_returnsError() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "newuser")
                        .param("firstName", "Тест")
                        .param("lastName", "Тестов")
                        .param("email", "new@example.com")
                        .param("password", "secret1")
                        .param("confirmPassword", "secret2"))
                .andExpect(status().isOk())
                .andExpect(hasErrorsFor("confirmPassword"));

        verify(userService, never()).register(any());
    }

    @Test
    @DisplayName("Регистрация: занятый логин возвращает ошибку у поля логина")
    void register_takenUsername_returnsError() throws Exception {
        when(userService.usernameTaken("newuser")).thenReturn(true);

        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "newuser")
                        .param("firstName", "Тест")
                        .param("lastName", "Тестов")
                        .param("email", "new@example.com")
                        .param("password", "secret1")
                        .param("confirmPassword", "secret1"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(hasErrorsFor("username"));

        verify(userService, never()).register(any());
    }

    @Test
    @DisplayName("Регистрация: корректные данные, пользователь создаётся и происходит переход на вход")
    void register_validData_createsUserAndRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "newuser")
                        .param("firstName", "Тест")
                        .param("lastName", "Тестов")
                        .param("email", "new@example.com")
                        .param("password", "secret1")
                        .param("confirmPassword", "secret1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        verify(userService).register(any(RegisterForm.class));
    }

    // ------------------------------------------------------------ формы администратора

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Курс: пустое название, нет преподавателя и дата окончания в прошлом")
    void adminCreateCourse_invalid_returnsErrors() throws Exception {
        when(courseService.getAll()).thenReturn(List.of());
        when(teacherService.getAll()).thenReturn(List.of());

        mockMvc.perform(post("/courses").with(csrf())
                        .param("title", "")
                        .param("enrollUntil", LocalDate.now().minusDays(1).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("courses"))
                .andExpect(hasErrorsFor("title", "teacherId", "enrollUntil"));

        verify(courseService, never()).createFromForm(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Курс: корректные данные сохраняются")
    void adminCreateCourse_valid_createsCourse() throws Exception {
        when(teacherService.exists(3L)).thenReturn(true);

        mockMvc.perform(post("/courses").with(csrf())
                        .param("title", "Новый курс")
                        .param("teacherId", "3")
                        .param("enrollUntil", LocalDate.now().plusDays(10).toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/courses"));

        verify(courseService).createFromForm(any(CourseForm.class), eq(3L));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Студент: пустые имя и фамилия, некорректный email")
    void adminCreateStudent_invalid_returnsErrors() throws Exception {
        when(studentService.getAll()).thenReturn(List.of());

        mockMvc.perform(post("/students").with(csrf())
                        .param("firstName", "")
                        .param("lastName", "")
                        .param("email", "x"))
                .andExpect(status().isOk())
                .andExpect(view().name("students"))
                .andExpect(hasErrorsFor("firstName", "lastName", "email"));

        verify(studentService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Студент: email уже занят другим студентом")
    void adminCreateStudent_duplicateEmail_returnsError() throws Exception {
        when(studentService.getAll()).thenReturn(List.of());
        when(studentService.emailExists("taken@example.com")).thenReturn(true);

        mockMvc.perform(post("/students").with(csrf())
                        .param("firstName", "Пётр")
                        .param("lastName", "Петров")
                        .param("email", "taken@example.com"))
                .andExpect(status().isOk())
                .andExpect(hasErrorsFor("email"));

        verify(studentService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Преподаватель: форма без данных учётной записи не принимается")
    void adminCreateTeacher_invalid_returnsErrors() throws Exception {
        when(teacherService.getAll()).thenReturn(List.of());

        mockMvc.perform(post("/teachers").with(csrf())
                        .param("firstName", "Илья")
                        .param("lastName", "Волков")
                        .param("subject", "Математика")
                        .param("username", "t")
                        .param("email", "no-at")
                        .param("password", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("teachers"))
                .andExpect(hasErrorsFor("username", "email", "password"));

        verify(teacherService, never()).createWithAccount(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Запись (админ): для статуса passed обязательна оценка")
    void adminEditEnrollment_passedWithoutGrade_returnsError() throws Exception {
        com.example.demo.dto.EnrollmentRow row = new com.example.demo.dto.EnrollmentRow();
        row.setId(10L);
        when(enrollmentService.rowsAll()).thenReturn(List.of(row));

        mockMvc.perform(post("/enrollments/10/edit").with(csrf()).param("status", "passed"))
                .andExpect(status().isOk())
                .andExpect(view().name("enrollment-edit"))
                .andExpect(hasErrorsFor("grade"));

        verify(enrollmentService, never()).adminUpdate(anyLong(), any(), any());
    }

    // ------------------------------------------------------------ кабинет преподавателя

    private Teacher prepareTeacherAndCourse() {
        Teacher t = new Teacher();
        t.setId(7L);
        when(teacherService.findByUsername("teacher1")).thenReturn(Optional.of(t));

        Enrollment e = new Enrollment();
        e.setId(5L);
        e.setCourseId(3L);
        when(enrollmentService.getById(5L)).thenReturn(e);

        Course c = new Course();
        c.setId(3L);
        c.setTitle("Алгебра");
        when(courseService.getOwned(3L, 7L)).thenReturn(c);
        when(enrollmentService.rowsForCourse(3L)).thenReturn(List.of());
        return t;
    }

    @Test
    @WithMockUser(username = "teacher1", roles = "TEACHER")
    @DisplayName("Преподаватель открывает список своих курсов")
    void teacher_canOpenOwnCourses() throws Exception {
        Teacher t = new Teacher();
        t.setId(7L);
        when(teacherService.findByUsername("teacher1")).thenReturn(Optional.of(t));
        when(courseService.findByTeacherId(7L)).thenReturn(List.of());

        mockMvc.perform(get("/teacher/courses"))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher-courses"))
                .andExpect(model().attributeExists("courses"));
    }

    @Test
    @WithMockUser(username = "teacher1", roles = "TEACHER")
    @DisplayName("Преподаватель объявляет запись: дата окончания в прошлом отклоняется")
    void teacherCreateCourse_pastDeadline_returnsError() throws Exception {
        Teacher t = new Teacher();
        t.setId(7L);
        when(teacherService.findByUsername("teacher1")).thenReturn(Optional.of(t));
        when(courseService.findByTeacherId(7L)).thenReturn(List.of());

        mockMvc.perform(post("/teacher/courses").with(csrf())
                        .param("title", "Курс")
                        .param("enrollUntil", LocalDate.now().minusDays(2).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher-courses"))
                .andExpect(hasErrorsFor("enrollUntil"));

        verify(courseService, never()).createFromForm(any(), any());
    }

    @ParameterizedTest(name = "оценка \"{0}\" отклоняется")
    @ValueSource(strings = {"0", "11", "-3", "abc", ""})
    @WithMockUser(username = "teacher1", roles = "TEACHER")
    @DisplayName("Оценка вне диапазона 1..10, не число или пустая: ошибка, оценка не сохраняется")
    void teacherGrade_invalid_returnsErrors(String value) throws Exception {
        prepareTeacherAndCourse();

        mockMvc.perform(post("/teacher/enrollments/5/grade").with(csrf()).param("grade", value))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher-course"))
                .andExpect(hasErrorsFor("grade"))
                .andExpect(model().attribute("errorEnrollmentId", 5L));

        verify(enrollmentService, never()).gradeByTeacher(anyLong(), anyLong(), anyInt());
    }

    @Test
    @WithMockUser(username = "teacher1", roles = "TEACHER")
    @DisplayName("Корректная оценка: вызывается бизнес-логика и происходит возврат к списку студентов курса")
    void teacherGrade_valid_savesGrade() throws Exception {
        prepareTeacherAndCourse();

        mockMvc.perform(post("/teacher/enrollments/5/grade").with(csrf()).param("grade", "8"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/courses/3"));

        verify(enrollmentService).gradeByTeacher(7L, 5L, 8);
    }

    @Test
    @WithMockUser(username = "teacher1", roles = "TEACHER")
    @DisplayName("Преподаватель не может оценивать студентов чужого курса: 403")
    void teacherGrade_foreignCourse_isForbidden() throws Exception {
        Teacher t = new Teacher();
        t.setId(7L);
        when(teacherService.findByUsername("teacher1")).thenReturn(Optional.of(t));
        Enrollment e = new Enrollment();
        e.setId(5L);
        e.setCourseId(3L);
        when(enrollmentService.getById(5L)).thenReturn(e);
        when(courseService.getOwned(3L, 7L)).thenThrow(new AccessDeniedException("чужой курс"));

        mockMvc.perform(post("/teacher/enrollments/5/grade").with(csrf()).param("grade", "8"))
                .andExpect(status().isForbidden());

        verify(enrollmentService, never()).gradeByTeacher(anyLong(), anyLong(), anyInt());
    }
}
