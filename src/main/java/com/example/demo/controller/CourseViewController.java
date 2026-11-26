package com.example.demo.controller;

import com.example.demo.domain.Course;
import com.example.demo.dto.CourseForm;
import com.example.demo.service.CourseService;
import com.example.demo.service.TeacherService;
import com.example.demo.util.FormErrors;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

/** Каталог курсов (чтение — всем) и управление курсами (админ). */
@Controller
@RequestMapping("/courses")
public class CourseViewController {

    private final CourseService courseService;
    private final TeacherService teacherService;

    public CourseViewController(CourseService courseService,
                                TeacherService teacherService) {
        this.courseService = courseService;
        this.teacherService = teacherService;
    }

    @GetMapping
    public String list(Model model) {
        fill(model);
        model.addAttribute("form", new CourseForm());
        return "courses";
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("form") CourseForm form,
                      BindingResult result,
                      Model model,
                      RedirectAttributes ra) {
        checkTeacher(form, result);
        if (form.getEnrollUntil() != null && form.getEnrollUntil().isBefore(LocalDate.now())) {
            result.rejectValue("enrollUntil", "past", "Дата окончания записи не может быть в прошлом");
        }
        if (result.hasErrors()) {
            fill(model);
            model.addAttribute("errors", FormErrors.from(result));
            return "courses";
        }
        courseService.createFromForm(form, form.getTeacherId());
        ra.addFlashAttribute("flash", "Курс добавлен");
        return "redirect:/courses";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Course c = courseService.getById(id);
        CourseForm form = new CourseForm();
        form.setTitle(c.getTitle());
        form.setTheme(c.getTheme());
        form.setDescription(c.getDescription());
        form.setEnrollUntil(c.getEnrollUntil());
        form.setTeacherId(c.getTeacherId());
        model.addAttribute("course", c);
        model.addAttribute("form", form);
        model.addAttribute("teachers", teacherService.getAll());
        return "course-edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") CourseForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes ra) {
        Course existing = courseService.getById(id);
        checkTeacher(form, result);
        // прошедшую дату можно оставить как есть (курс просто закрыт), но нельзя выставить новую прошедшую
        if (form.getEnrollUntil() != null
                && form.getEnrollUntil().isBefore(LocalDate.now())
                && !form.getEnrollUntil().equals(existing.getEnrollUntil())) {
            result.rejectValue("enrollUntil", "past", "Дата окончания записи не может быть в прошлом");
        }
        if (result.hasErrors()) {
            model.addAttribute("course", existing);
            model.addAttribute("teachers", teacherService.getAll());
            model.addAttribute("errors", FormErrors.from(result));
            return "course-edit";
        }
        courseService.updateFromForm(id, form);
        ra.addFlashAttribute("flash", "Курс сохранён");
        return "redirect:/courses";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        courseService.delete(id);
        ra.addFlashAttribute("flash", "Курс удалён вместе с записями на него");
        return "redirect:/courses";
    }

    private void checkTeacher(CourseForm form, BindingResult result) {
        if (form.getTeacherId() == null) {
            result.rejectValue("teacherId", "required", "Выберите преподавателя");
        } else if (!teacherService.exists(form.getTeacherId())) {
            result.rejectValue("teacherId", "unknown", "Такого преподавателя нет");
        }
    }

    private void fill(Model model) {
        model.addAttribute("courses", courseService.getAll());
        model.addAttribute("teachers", teacherService.getAll());
    }
}
