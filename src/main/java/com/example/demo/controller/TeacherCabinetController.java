package com.example.demo.controller;

import com.example.demo.domain.Course;
import com.example.demo.domain.Teacher;
import com.example.demo.dto.CourseForm;
import com.example.demo.dto.GradeForm;
import com.example.demo.service.CourseService;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.TeacherService;
import com.example.demo.util.FormErrors;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Map;

/** Кабинет преподавателя: объявление записи на курс, список студентов, выставление оценок. */
@Controller
@RequestMapping("/teacher")
public class TeacherCabinetController {

    private final TeacherService teacherService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public TeacherCabinetController(TeacherService teacherService,
                                    CourseService courseService,
                                    EnrollmentService enrollmentService) {
        this.teacherService = teacherService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/courses")
    public String courses(Principal principal, Model model) {
        Teacher t = teacherService.findByUsername(principal.getName()).orElse(null);
        if (t == null) {
            model.addAttribute("noProfile", true);
            return "teacher-courses";
        }
        fillCourses(model, t);
        model.addAttribute("form", new CourseForm());
        return "teacher-courses";
    }

    /** Преподаватель объявляет запись на свой курс. */
    @PostMapping("/courses")
    public String createCourse(@Valid @ModelAttribute("form") CourseForm form,
                               BindingResult result,
                               Principal principal,
                               Model model,
                               RedirectAttributes ra) {
        Teacher t = teacherService.findByUsername(principal.getName())
                .orElseThrow(() -> new AccessDeniedException("Нет профиля преподавателя"));
        if (form.getEnrollUntil() != null && form.getEnrollUntil().isBefore(LocalDate.now())) {
            result.rejectValue("enrollUntil", "past", "Дата окончания записи не может быть в прошлом");
        }
        if (result.hasErrors()) {
            fillCourses(model, t);
            model.addAttribute("errors", FormErrors.from(result));
            return "teacher-courses";
        }
        courseService.createFromForm(form, t.getId());
        ra.addFlashAttribute("flash", "Запись на курс объявлена");
        return "redirect:/teacher/courses";
    }

    @GetMapping("/courses/{id}")
    public String course(@PathVariable Long id, Principal principal, Model model) {
        Teacher t = currentTeacher(principal);
        Course c = courseService.getOwned(id, t.getId());
        fillCourse(model, c);
        return "teacher-course";
    }

    /** Оценка: запись active -> passed, оценка сохраняется в архив (grades). */
    @PostMapping("/enrollments/{id}/grade")
    public String grade(@PathVariable Long id,
                        @Valid @ModelAttribute("gradeForm") GradeForm gradeForm,
                        BindingResult result,
                        Principal principal,
                        Model model,
                        RedirectAttributes ra) {
        Teacher t = currentTeacher(principal);
        com.example.demo.domain.Enrollment e = enrollmentService.getById(id);
        Course c = courseService.getOwned(e.getCourseId(), t.getId());

        if (result.hasErrors()) {
            fillCourse(model, c);
            model.addAttribute("errors", FormErrors.from(result));
            model.addAttribute("errorEnrollmentId", id);
            return "teacher-course";
        }
        try {
            enrollmentService.gradeByTeacher(t.getId(), id, gradeForm.getGrade());
        } catch (IllegalStateException ex) {
            fillCourse(model, c);
            model.addAttribute("errors", Map.of("grade", ex.getMessage()));
            model.addAttribute("errorEnrollmentId", id);
            return "teacher-course";
        }
        ra.addFlashAttribute("flash", "Оценка выставлена, запись перенесена в архив");
        return "redirect:/teacher/courses/" + c.getId();
    }

    private Teacher currentTeacher(Principal principal) {
        return teacherService.findByUsername(principal.getName())
                .orElseThrow(() -> new AccessDeniedException("Нет профиля преподавателя"));
    }

    private void fillCourses(Model model, Teacher t) {
        model.addAttribute("teacher", t);
        model.addAttribute("courses", courseService.findByTeacherId(t.getId()));
    }

    private void fillCourse(Model model, Course c) {
        model.addAttribute("course", c);
        model.addAttribute("rows", enrollmentService.rowsForCourse(c.getId()));
    }
}
