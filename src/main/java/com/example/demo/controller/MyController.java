package com.example.demo.controller;

import com.example.demo.domain.Student;
import com.example.demo.dto.EnrollmentRow;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Личный кабинет студента: текущие курсы и архив с оценками. */
@Controller
public class MyController {

    private final UserService userService;
    private final EnrollmentService enrollmentService;

    public MyController(UserService userService, EnrollmentService enrollmentService) {
        this.userService = userService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/my")
    public String my(Principal principal, Model model) {
        Optional<Student> student = userService.findStudentByUsername(principal.getName());
        if (student.isEmpty()) {
            model.addAttribute("noProfile", true);
            return "my";
        }

        List<EnrollmentRow> active = new ArrayList<>();
        List<EnrollmentRow> archive = new ArrayList<>();
        int sum = 0;
        for (EnrollmentRow r : enrollmentService.rowsForStudent(student.get().getId())) {
            if (EnrollmentService.STATUS_PASSED.equals(r.getStatus())) {
                archive.add(r);
                if (r.getGrade() != null) {
                    sum += r.getGrade();
                }
            } else {
                active.add(r);
            }
        }
        model.addAttribute("student", student.get());
        model.addAttribute("active", active);
        model.addAttribute("archive", archive);
        if (!archive.isEmpty()) {
            model.addAttribute("average", String.format("%.1f", (double) sum / archive.size()));
        }
        return "my";
    }
}
