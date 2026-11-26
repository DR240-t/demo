package com.example.demo.controller;

import com.example.demo.domain.Grade;
import com.example.demo.service.GradeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grades")
public class GradeController {
    private final GradeService service;

    public GradeController(GradeService service){
        this.service = service;
    }

    @GetMapping
    public Iterable<Grade> all(){
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Grade one(@PathVariable Long id){
        return service.getById(id);
    }

    @PostMapping
    public Grade create(@jakarta.validation.Valid @RequestBody Grade g){
        return service.create(g);
    }

    @PutMapping("/{id}")
    public Grade update(@PathVariable Long id, @jakarta.validation.Valid @RequestBody Grade g){
        g.setId(id);
        return service.update(g);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id){
        service.delete(id);
    }
}
