package com.example.demo.web;

import com.example.demo.domain.Enrollment;
import com.example.demo.domain.Student;
import com.example.demo.dto.EnrollmentRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** Основной сценарий авторизованного пользователя: запись на курс и личный кабинет. */
class StudentScenarioMvcTest extends AbstractMvcTest {

    private static Student student(Long id) {
        Student s = new Student();
        s.setId(id);
        s.setFirstName("Иван");
        s.setLastName("Иванов");
        return s;
    }

    private static EnrollmentRow row(Long id, String title, String status, Integer grade) {
        EnrollmentRow r = new EnrollmentRow();
        r.setId(id);
        r.setCourseTitle(title);
        r.setStatus(status);
        r.setGrade(grade);
        return r;
    }

    @Test
    @WithMockUser(username = "student1", roles = "USER")
    @DisplayName("Студент открывает форму записи")
    void user_canOpenEnrollForm() throws Exception {
        when(userService.findStudentByUsername("student1")).thenReturn(Optional.of(student(10L)));
        when(courseService.getAll()).thenReturn(List.of());

        mockMvc.perform(get("/enroll"))
                .andExpect(status().isOk())
                .andExpect(view().name("enroll"))
                .andExpect(model().attribute("noProfile", false));
    }

    @Test
    @WithMockUser(username = "student1", roles = "USER")
    @DisplayName("Студент записывается на курс: вызывается бизнес-логика, в модели сообщение об успехе")
    void user_canEnrollInCourse() throws Exception {
        Enrollment created = new Enrollment();
        created.setId(77L);
        when(userService.findStudentByUsername("student1")).thenReturn(Optional.of(student(10L)));
        when(enrollmentService.enrollStudent(10L, 5L)).thenReturn(created);
        when(enrollmentService.getRecommendations(10L, 5L)).thenReturn(List.of());
        when(courseService.getAll()).thenReturn(List.of());

        mockMvc.perform(post("/enroll").param("courseId", "5").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("enroll"))
                .andExpect(model().attribute("message", containsString("77")))
                .andExpect(model().attributeDoesNotExist("error"));

        verify(enrollmentService).enrollStudent(10L, 5L);
    }

    @Test
    @WithMockUser(username = "student1", roles = "USER")
    @DisplayName("Студент записывается только от своего имени: чужой studentId из запроса игнорируется")
    void user_cannotEnrollSomeoneElse() throws Exception {
        Enrollment created = new Enrollment();
        created.setId(1L);
        when(userService.findStudentByUsername("student1")).thenReturn(Optional.of(student(10L)));
        when(enrollmentService.enrollStudent(10L, 5L)).thenReturn(created);
        when(courseService.getAll()).thenReturn(List.of());

        mockMvc.perform(post("/enroll")
                        .param("courseId", "5")
                        .param("studentId", "999")   // попытка записать другого студента
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(enrollmentService).enrollStudent(10L, 5L);
        verify(enrollmentService, never()).enrollStudent(org.mockito.ArgumentMatchers.eq(999L), any());
    }

    @Test
    @WithMockUser(username = "student1", roles = "USER")
    @DisplayName("Ошибка записи (например, повторная) возвращается в модель и показывается пользователю")
    void user_enrollmentErrorIsShown() throws Exception {
        when(userService.findStudentByUsername("student1")).thenReturn(Optional.of(student(10L)));
        when(enrollmentService.enrollStudent(10L, 5L))
                .thenThrow(new RuntimeException("Студент уже записан на этот курс"));
        when(courseService.getAll()).thenReturn(List.of());

        mockMvc.perform(post("/enroll").param("courseId", "5").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("enroll"))
                .andExpect(model().attribute("error", true))
                .andExpect(model().attribute("message", "Студент уже записан на этот курс"));
    }

    @Test
    @WithMockUser(username = "student1", roles = "USER")
    @DisplayName("Личный кабинет: текущие курсы отдельно, архив с оценками и средним баллом отдельно")
    void user_seesOwnCoursesAndArchive() throws Exception {
        when(userService.findStudentByUsername("student1")).thenReturn(Optional.of(student(10L)));
        when(enrollmentService.rowsForStudent(10L)).thenReturn(List.of(
                row(1L, "Алгебра", "active", null),
                row(2L, "Физика", "passed", 8)));

        mockMvc.perform(get("/my"))
                .andExpect(status().isOk())
                .andExpect(view().name("my"))
                .andExpect(model().attribute("active", hasSize(1)))
                .andExpect(model().attribute("archive", hasSize(1)))
                .andExpect(model().attribute("average", String.format("%.1f", 8.0)));
    }

    @Test
    @WithMockUser(username = "ghost", roles = "USER")
    @DisplayName("Если у учётной записи нет профиля студента, кабинет сообщает об этом, а не падает")
    void user_withoutStudentProfile_seesNoProfileFlag() throws Exception {
        when(userService.findStudentByUsername("ghost")).thenReturn(Optional.empty());

        mockMvc.perform(get("/my"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("noProfile", true));
    }
}
