package com.example.demo.service;

import com.example.demo.domain.Grade;
import com.example.demo.repository.GradeRepository;
import org.springframework.stereotype.Service;

@Service
public class GradeService {
    private final GradeRepository repository;

    public GradeService(GradeRepository repository) {
        this.repository = repository;
    }

    public Iterable<Grade> getAll() {
        return repository.findAll();
    }

    public Grade getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Оценка не найдена: " + id));
    }

    public Grade create(Grade g) {
        return repository.save(g);
    }

    public Grade update(Grade g) {
        return repository.save(g);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
