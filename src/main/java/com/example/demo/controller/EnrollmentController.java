package com.example.demo.controller;

import com.example.demo.domain.Enrollment;
import com.example.demo.service.EnrollmentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @GetMapping
    public Iterable<Enrollment> all() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Enrollment one(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public Enrollment create(@jakarta.validation.Valid @RequestBody Enrollment e) {
        return service.create(e);
    }

    @PutMapping("/{id}")
    public Enrollment update(@PathVariable Long id, @jakarta.validation.Valid @RequestBody Enrollment e) {
        e.setId(id);
        return service.update(e);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/enroll")
    public Enrollment enroll(@RequestParam Long studentId, @RequestParam Long courseId) {
        return service.enrollStudent(studentId, courseId);
    }
}
