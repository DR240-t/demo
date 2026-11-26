package com.example.demo.controller;

import com.example.demo.domain.Course;
import com.example.demo.service.CourseService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService service;

    public CourseController(CourseService service){
        this.service = service;
    }

    @GetMapping
    public Iterable<Course> all(){
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Course one(@PathVariable Long id){
        return service.getById(id);
    }

    @PostMapping
    public Course create(@jakarta.validation.Valid @RequestBody Course c){
        return service.create(c);
    }

    @PutMapping("/{id}")
    public Course update(@PathVariable Long id, @jakarta.validation.Valid @RequestBody Course c){
        c.setId(id);
        return service.update(c);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        service.delete(id);
    }

}
