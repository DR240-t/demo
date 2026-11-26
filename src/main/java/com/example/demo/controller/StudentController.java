package com.example.demo.controller;

import com.example.demo.domain.Student;
import com.example.demo.service.StudentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    private final StudentService service;

    public StudentController(StudentService service){
        this.service = service;
    }

    @GetMapping
    public Iterable<Student> all(){
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Student one(@PathVariable Long id){
        return service.getById(id);
    }

    @PostMapping
    public Student create(@jakarta.validation.Valid @RequestBody Student s){
        return service.create(s);
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @jakarta.validation.Valid @RequestBody Student s){
        s.setId(id);
        return service.update(s);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        service.delete(id);
    }
}
