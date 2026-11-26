package com.example.demo.controller;

import com.example.demo.dto.RegisterForm;
import com.example.demo.service.UserService;
import com.example.demo.util.FormErrors;
import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Map;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form,
                           BindingResult result,
                           Model model) {

        if (!result.hasFieldErrors("username") && userService.usernameTaken(form.getUsername())) {
            result.rejectValue("username", "taken", "Пользователь с таким логином уже существует");
        }
        if (!result.hasFieldErrors("email") && userService.emailTaken(form.getEmail())) {
            result.rejectValue("email", "taken", "Пользователь с таким email уже существует");
        }
        if (!result.hasFieldErrors("password") && !result.hasFieldErrors("confirmPassword")
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Пароли не совпадают");
        }

        if (result.hasErrors()) {
            model.addAttribute("errors", FormErrors.from(result));
            return "register";
        }

        try {
            userService.register(form);
        } catch (DuplicateKeyException ex) {
            model.addAttribute("errors", Map.of("global", "Логин или email уже заняты"));
            return "register";
        } catch (IllegalStateException ex) {
            model.addAttribute("errors", Map.of("global", ex.getMessage()));
            return "register";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/403")
    public String forbidden() {
        return "403";
    }
}
