package com.example.demo.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Разграничение прав: гость, студент, преподаватель, администратор. */
class SecurityAccessMvcTest extends AbstractMvcTest {

    // ------------------------------------------------------------ гость

    @Test
    @DisplayName("Гость открывает главную, вход, регистрацию и каталог")
    void anonymous_canOpenPublicPages() throws Exception {
        when(courseService.getAll()).thenReturn(List.of());
        when(teacherService.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
        mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
        mockMvc.perform(get("/register")).andExpect(status().isOk()).andExpect(view().name("register"));
        mockMvc.perform(get("/courses")).andExpect(status().isOk()).andExpect(view().name("courses"));
    }

    @Test
    @DisplayName("Гость не попадает в админ-панель: перенаправление на страницу входа")
    void anonymous_isRedirectedToLoginFromAdminPages() throws Exception {
        for (String url : List.of("/students", "/teachers", "/enrollments", "/teacher/courses", "/my")) {
            mockMvc.perform(get(url))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    @DisplayName("Гость не может записаться на курс")
    void anonymous_cannotEnroll() throws Exception {
        mockMvc.perform(get("/enroll"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/enroll").param("courseId", "1").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verify(enrollmentService, never()).enrollStudent(any(), any());
    }

    @Test
    @DisplayName("Гость не может изменять каталог: POST /courses не выполняется")
    void anonymous_cannotCreateCourse() throws Exception {
        mockMvc.perform(post("/courses").param("title", "Хак").with(csrf()))
                .andExpect(status().is3xxRedirection());

        verify(courseService, never()).createFromForm(any(), any());
    }

    // ------------------------------------------------------------ студент (ROLE_USER)

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Студент получает 403 на страницах админ-панели")
    void user_getsForbiddenOnAdminPages() throws Exception {
        for (String url : List.of("/students", "/teachers", "/enrollments", "/courses/1/edit", "/students/1/edit")) {
            mockMvc.perform(get(url))
                    .andExpect(status().isForbidden())
                    .andExpect(forwardedUrl("/403"));
        }
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Студент не может удалять данные: POST на удаление даёт 403, сервис не вызывается")
    void user_cannotDelete() throws Exception {
        mockMvc.perform(post("/courses/1/delete").with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/students/1/delete").with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/teachers/1/delete").with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/enrollments/1/delete").with(csrf())).andExpect(status().isForbidden());

        verify(courseService, never()).delete(any());
        verify(studentService, never()).delete(any());
        verify(teacherService, never()).delete(any());
        verify(enrollmentService, never()).delete(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Студент не открывает кабинет преподавателя")
    void user_cannotOpenTeacherCabinet() throws Exception {
        mockMvc.perform(get("/teacher/courses")).andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------ преподаватель (ROLE_TEACHER)

    @Test
    @WithMockUser(roles = "TEACHER")
    @DisplayName("Преподаватель не открывает админ-панель и сценарий записи студента")
    void teacher_getsForbiddenOnAdminAndStudentPages() throws Exception {
        for (String url : List.of("/students", "/teachers", "/enrollments", "/enroll", "/my")) {
            mockMvc.perform(get(url)).andExpect(status().isForbidden());
        }
    }

    // ------------------------------------------------------------ администратор (ROLE_ADMIN)

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Администратор открывает админ-панель")
    void admin_canOpenAdminPages() throws Exception {
        when(studentService.getAll()).thenReturn(List.of());
        when(teacherService.getAll()).thenReturn(List.of());
        when(courseService.getAll()).thenReturn(List.of());
        when(enrollmentService.rowsAll()).thenReturn(List.of());

        mockMvc.perform(get("/students")).andExpect(status().isOk()).andExpect(view().name("students"));
        mockMvc.perform(get("/teachers")).andExpect(status().isOk()).andExpect(view().name("teachers"));
        mockMvc.perform(get("/courses")).andExpect(status().isOk()).andExpect(view().name("courses"));
        mockMvc.perform(get("/enrollments")).andExpect(status().isOk()).andExpect(view().name("enrollments"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Администратор может удалять: сервис вызывается, происходит редирект")
    void admin_canDelete() throws Exception {
        mockMvc.perform(post("/courses/5/delete").with(csrf()))
                .andExpect(status().is3xxRedirection());

        verify(courseService).delete(5L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Администратор не пользуется сценарием студента: /enroll даёт 403")
    void admin_cannotUseStudentScenario() throws Exception {
        mockMvc.perform(get("/enroll")).andExpect(status().isForbidden());
        mockMvc.perform(get("/my")).andExpect(status().isForbidden());
    }

    // ------------------------------------------------------------ CSRF

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST без CSRF-токена отклоняется")
    void post_withoutCsrf_isForbidden() throws Exception {
        mockMvc.perform(post("/courses/5/delete")).andExpect(status().isForbidden());

        verify(courseService, never()).delete(any());
    }
}