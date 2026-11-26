package com.example.demo.controller;

import com.example.demo.domain.Teacher;
import com.example.demo.service.TeacherService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {
    private final TeacherService service;

    public TeacherController(TeacherService service){
        this.service = service;
    }

    @GetMapping
    public Iterable<Teacher> all(){
        return service.getAll();
    }
    @GetMapping("/{id}")
    public Teacher one(@PathVariable Long id){
        return service.getById(id);
    }

    @PostMapping
    public Teacher create(@jakarta.validation.Valid @RequestBody Teacher t){
        return service.create(t);
    }

    @PutMapping("/{id}")
    public Teacher update(@PathVariable Long id, @jakarta.validation.Valid @RequestBody Teacher t){
        t.setId(id);
        return service.update(t);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        service.delete(id);
    }

}
