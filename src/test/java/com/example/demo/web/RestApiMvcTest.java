package com.example.demo.web;

import com.example.demo.domain.Course;
import com.example.demo.domain.Grade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** REST API (/api/**): JSON, права доступа и валидация тела запроса. */
class RestApiMvcTest extends AbstractMvcTest {

    @Test
    @DisplayName("Каталог курсов в JSON доступен без входа")
    void getCourses_isPublicAndReturnsJson() throws Exception {
        Course c = new Course();
        c.setId(1L);
        c.setTitle("Алгебра");
        when(courseService.getAll()).thenReturn(List.of(c));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Алгебра"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/courses: невалидный объект (пустое название, нет преподавателя) возвращает 400")
    void postCourse_invalidBody_returns400() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"description\":\"x\"}"))
                .andExpect(status().isBadRequest());

        verify(courseService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/courses: корректный объект сохраняется (CSRF-токен для API не нужен)")
    void postCourse_validBody_isCreated() throws Exception {
        when(courseService.create(any(Course.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Алгебра\",\"teacherId\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Алгебра"));

        verify(courseService).create(any(Course.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Студент не может изменять данные через API: 403")
    void user_cannotModifyViaApi() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Хак\",\"teacherId\":3}"))
                .andExpect(status().isForbidden());

        verify(courseService, never()).create(any());
    }

    @Test
    @DisplayName("Гость не может изменять данные через API: перенаправление на вход")
    void anonymous_cannotModifyViaApi() throws Exception {
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Хак\",\"teacherId\":3}"))
                .andExpect(status().is3xxRedirection());

        verify(courseService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Список студентов через API только для администратора")
    void getStudents_forbiddenForUser() throws Exception {
        mockMvc.perform(get("/api/students")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PUT /api/students/{id}: некорректный email возвращает 400")
    void putStudent_invalidEmail_returns400() throws Exception {
        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Иван\",\"lastName\":\"Иванов\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest());

        verify(studentService, never()).update(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/grades: оценка вне диапазона 1..10 и пустое тело отклоняются")
    void postGrade_invalidBody_returns400() throws Exception {
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enrollmentId\":1,\"grade\":99}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        verify(gradeService, never()).create(any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/grades: корректная оценка сохраняется")
    void postGrade_validBody_isSaved() throws Exception {
        when(gradeService.create(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"enrollmentId\":1,\"grade\":8}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value(8));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/enrollments: без студента и курса запись не создаётся")
    void postEnrollment_missingFields_returns400() throws Exception {
        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"active\"}"))
                .andExpect(status().isBadRequest());

        verify(enrollmentService, never()).create(any());
    }
}
