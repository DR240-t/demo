package com.example.demo.controller;

import com.example.demo.domain.Teacher;
import com.example.demo.dto.AccountForm;
import com.example.demo.dto.TeacherCreateForm;
import com.example.demo.service.TeacherService;
import com.example.demo.service.UserService;
import com.example.demo.util.FormErrors;
import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/** Админ: преподаватели (вместе с учётными записями). */
@Controller
@RequestMapping("/teachers")
public class TeacherViewController {

    private final TeacherService service;
    private final UserService userService;

    public TeacherViewController(TeacherService service, UserService userService) {
        this.service = service;
        this.userService = userService;
    }

    @InitBinder("form")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id", "userId");
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("teachers", service.getAll());
        model.addAttribute("form", new TeacherCreateForm());
        return "teachers";
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("form") TeacherCreateForm form,
                      BindingResult result,
                      Model model,
                      RedirectAttributes ra) {
        userService.rejectIfTaken(form.getUsername(), form.getEmail(), result);
        if (result.hasErrors()) {
            model.addAttribute("teachers", service.getAll());
            model.addAttribute("errors", FormErrors.from(result));
            return "teachers";
        }
        try {
            service.createWithAccount(form);
        } catch (DuplicateKeyException ex) {
            model.addAttribute("teachers", service.getAll());
            model.addAttribute("errors", Map.of("global", "Логин или email уже заняты"));
            return "teachers";
        }
        ra.addFlashAttribute("flash", "Преподаватель добавлен, учётная запись создана");
        return "redirect:/teachers";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Teacher t = service.getById(id);
        model.addAttribute("teacher", t);
        model.addAttribute("form", t);
        model.addAttribute("accountForm", new AccountForm());
        return "teacher-edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") Teacher form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("teacher", service.getById(id));
            model.addAttribute("accountForm", new AccountForm());
            model.addAttribute("errors", FormErrors.from(result));
            return "teacher-edit";
        }
        service.updateDetails(id, form);
        ra.addFlashAttribute("flash", "Данные преподавателя сохранены");
        return "redirect:/teachers";
    }

    /** Создать учётную запись для преподавателя, у которого её ещё нет. */
    @PostMapping("/{id}/account")
    public String attachAccount(@PathVariable Long id,
                                @Valid @ModelAttribute("accountForm") AccountForm accountForm,
                                BindingResult result,
                                Model model,
                                RedirectAttributes ra) {
        userService.rejectIfTaken(accountForm.getUsername(), accountForm.getEmail(), result);
        if (result.hasErrors()) {
            Teacher t = service.getById(id);
            model.addAttribute("teacher", t);
            model.addAttribute("form", t);
            model.addAttribute("accountErrors", FormErrors.from(result));
            return "teacher-edit";
        }
        try {
            service.attachAccount(id, accountForm);
        } catch (IllegalStateException | DuplicateKeyException ex) {
            Teacher t = service.getById(id);
            model.addAttribute("teacher", t);
            model.addAttribute("form", t);
            model.addAttribute("accountErrors", Map.of("global", "Не удалось создать учётную запись: логин/email заняты или она уже есть"));
            return "teacher-edit";
        }
        ra.addFlashAttribute("flash", "Учётная запись преподавателя создана");
        return "redirect:/teachers/" + id + "/edit";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        service.delete(id);
        ra.addFlashAttribute("flash", "Преподаватель и его учётная запись удалены");
        return "redirect:/teachers";
    }
}
