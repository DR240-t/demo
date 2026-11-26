package com.example.demo.web;

import com.example.demo.service.CourseService;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.GradeService;
import com.example.demo.service.StudentService;
import com.example.demo.service.TeacherService;
import com.example.demo.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

/**
 * Основа интеграционных тестов Controller-слоя (Spring MockMvc + Spring Security).
 * Сервисы заменены Mockito-заглушками, поэтому проверяется именно слой контроллеров, фильтры безопасности и валидация.
 * Контекст приложения поднимается целиком, поэтому PostgreSQL из application.properties должен быть доступен.
 */
@Tag("integration")
@SpringBootTest
abstract class AbstractMvcTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    protected StudentService studentService;
    @MockitoBean
    protected TeacherService teacherService;
    @MockitoBean
    protected CourseService courseService;
    @MockitoBean
    protected EnrollmentService enrollmentService;
    @MockitoBean
    protected UserService userService;
    @MockitoBean
    protected GradeService gradeService;

    protected MockMvc mockMvc;

    @BeforeEach
    void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())   // подключает цепочку фильтров Spring Security
                .build();
    }

    /** Проверяет, что в модели есть карта ошибок валидации с сообщениями для указанных полей. */
    protected static ResultMatcher hasErrorsFor(String... fields) {
        return result -> {
            Object errors = result.getModelAndView().getModel().get("errors");
            assertNotNull(errors, "в модели нет атрибута errors");
            Map<?, ?> map = (Map<?, ?>) errors;
            for (String field : fields) {
                assertTrue(map.containsKey(field),
                        "нет ошибки для поля " + field + ", есть ошибки для: " + map.keySet());
            }
        };
    }
}
