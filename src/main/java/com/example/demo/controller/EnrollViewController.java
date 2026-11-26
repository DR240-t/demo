package com.example.demo.controller;

import com.example.demo.domain.Course;
import com.example.demo.domain.Enrollment;
import com.example.demo.domain.Student;
import com.example.demo.service.CourseService;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

/** Запись на курс: студент всегда берётся из текущей учётной записи, выбрать чужого нельзя. */
@Controller
@RequestMapping("/enroll")
public class EnrollViewController {

    private final EnrollmentService enrollmentService;
    private final UserService userService;
    private final CourseService courseService;

    public EnrollViewController(EnrollmentService enrollmentService,
                                UserService userService,
                                CourseService courseService) {
        this.enrollmentService = enrollmentService;
        this.userService = userService;
        this.courseService = courseService;
    }

    @GetMapping
    public String showForm(@RequestParam(required = false) Long courseId,
                           Principal principal,
                           Model model) {
        model.addAttribute("courses", courseService.getAll());
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("noProfile", userService.findStudentByUsername(principal.getName()).isEmpty());
        return "enroll";
    }

    @PostMapping
    public String submit(@RequestParam Long courseId,
                         Principal principal,
                         Model model) {
        Optional<Student> student = userService.findStudentByUsername(principal.getName());
        if (student.isEmpty()) {
            model.addAttribute("noProfile", true);
        } else {
            Long studentId = student.get().getId();
            try {
                Enrollment e = enrollmentService.enrollStudent(studentId, courseId);
                model.addAttribute("message", "Вы записаны на курс. Номер записи: " + e.getId());

                List<Course> recommendations = enrollmentService.getRecommendations(studentId, courseId);
                model.addAttribute("recommendations", recommendations);
            } catch (RuntimeException ex) {
                model.addAttribute("message", ex.getMessage());
                model.addAttribute("error", true);
            }
        }
        model.addAttribute("courses", courseService.getAll());
        model.addAttribute("selectedCourseId", courseId);
        return "enroll";
    }
}
