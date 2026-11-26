package com.example.demo.controller;

import com.example.demo.service.EnrollmentService;
import com.example.demo.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/students")
public class StudentCoursesViewController {

    private final StudentService studentService;
    private final EnrollmentService enrollmentService;

    public StudentCoursesViewController(StudentService studentService,
                                        EnrollmentService enrollmentService) {
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/{id}/courses")
    public String listCourses(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.getById(id));
        model.addAttribute("rows", enrollmentService.rowsForStudent(id));
        return "student-courses";
    }
}
