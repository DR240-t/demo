package com.example.demo.controller;

import com.example.demo.domain.Student;
import com.example.demo.service.StudentService;
import com.example.demo.util.FormErrors;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Админ: список студентов, добавление, редактирование, удаление. */
@Controller
@RequestMapping("/students")
public class StudentViewController {

    private final StudentService service;

    public StudentViewController(StudentService service) {
        this.service = service;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id", "userId");
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("students", service.getAll());
        model.addAttribute("form", new Student());
        return "students";
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("form") Student form,
                      BindingResult result,
                      Model model,
                      RedirectAttributes ra) {
        if (!result.hasFieldErrors("email") && service.emailExists(form.getEmail().trim())) {
            result.rejectValue("email", "taken", "Студент с таким email уже существует");
        }
        if (result.hasErrors()) {
            model.addAttribute("students", service.getAll());
            model.addAttribute("errors", FormErrors.from(result));
            return "students";
        }
        form.setEmail(form.getEmail().trim());
        form.setFirstName(form.getFirstName().trim());
        form.setLastName(form.getLastName().trim());
        service.create(form);
        ra.addFlashAttribute("flash", "Студент добавлен");
        return "redirect:/students";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("student", service.getById(id));
        model.addAttribute("form", service.getById(id));
        return "student-edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") Student form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes ra) {
        if (!result.hasFieldErrors("email") && service.emailTakenByOther(form.getEmail(), id)) {
            result.rejectValue("email", "taken", "Студент с таким email уже существует");
        }
        if (result.hasErrors()) {
            model.addAttribute("student", service.getById(id));
            model.addAttribute("errors", FormErrors.from(result));
            return "student-edit";
        }
        service.updateDetails(id, form);
        ra.addFlashAttribute("flash", "Данные студента сохранены");
        return "redirect:/students";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        service.delete(id);
        ra.addFlashAttribute("flash", "Студент удалён вместе с его записями");
        return "redirect:/students";
    }
}
