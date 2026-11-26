package com.example.demo.controller;

import com.example.demo.domain.Enrollment;
import com.example.demo.dto.EnrollmentEditForm;
import com.example.demo.service.CourseService;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.StudentService;
import com.example.demo.util.FormErrors;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/** Админ: все записи на курсы и оценки (архив). */
@Controller
@RequestMapping("/enrollments")
public class EnrollmentAdminController {

    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    private final CourseService courseService;

    public EnrollmentAdminController(EnrollmentService enrollmentService,
                                     StudentService studentService,
                                     CourseService courseService) {
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    @GetMapping
    public String list(Model model) {
        fill(model);
        return "enrollments";
    }

    @PostMapping
    public String add(@RequestParam Long studentId,
                      @RequestParam Long courseId,
                      Model model,
                      RedirectAttributes ra) {
        try {
            enrollmentService.enrollStudent(studentId, courseId);
        } catch (RuntimeException ex) {
            fill(model);
            model.addAttribute("errors", Map.of("global", ex.getMessage()));
            return "enrollments";
        }
        ra.addFlashAttribute("flash", "Студент записан на курс");
        return "redirect:/enrollments";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Enrollment e = enrollmentService.getById(id);
        EnrollmentEditForm form = new EnrollmentEditForm();
        form.setStatus(e.getStatus());
        enrollmentService.getGrade(id).ifPresent(g -> form.setGrade(g.getGrade()));
        model.addAttribute("form", form);
        model.addAttribute("row", rowOf(id));
        return "enrollment-edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") EnrollmentEditForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes ra) {
        if (!result.hasFieldErrors("status")
                && !EnrollmentService.STATUS_ACTIVE.equals(form.getStatus())
                && !EnrollmentService.STATUS_PASSED.equals(form.getStatus())) {
            result.rejectValue("status", "bad", "Недопустимый статус");
        }
        if (!result.hasFieldErrors("grade")
                && EnrollmentService.STATUS_PASSED.equals(form.getStatus())
                && form.getGrade() == null) {
            result.rejectValue("grade", "required", "Для статуса passed укажите оценку");
        }
        if (result.hasErrors()) {
            model.addAttribute("row", rowOf(id));
            model.addAttribute("errors", FormErrors.from(result));
            return "enrollment-edit";
        }
        enrollmentService.adminUpdate(id, form.getStatus(), form.getGrade());
        ra.addFlashAttribute("flash", "Запись сохранена");
        return "redirect:/enrollments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        enrollmentService.delete(id);
        ra.addFlashAttribute("flash", "Запись удалена");
        return "redirect:/enrollments";
    }

    private com.example.demo.dto.EnrollmentRow rowOf(Long id) {
        return enrollmentService.rowsAll().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Запись не найдена: " + id));
    }

    private void fill(Model model) {
        model.addAttribute("rows", enrollmentService.rowsAll());
        model.addAttribute("students", studentService.getAll());
        model.addAttribute("courses", courseService.getAll());
    }
}
