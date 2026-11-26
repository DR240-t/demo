package com.example.demo.service;

import com.example.demo.domain.Course;
import com.example.demo.dto.CourseForm;
import com.example.demo.repository.CourseRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {
    private final CourseRepository repository;

    public CourseService(CourseRepository repository) {
        this.repository = repository;
    }

    public Iterable<Course> getAll() {
        return repository.findAll();
    }

    public Course getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Курс не найден: " + id));
    }

    public Course create(Course c) {
        return repository.save(c);
    }

    public Course update(Course c) {
        return repository.save(c);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<Course> getCoursesByTheme(String theme) {
        return repository.findByTheme(theme);
    }

    public List<Course> findByTeacherId(Long teacherId) {
        return repository.findByTeacherId(teacherId);
    }

    /** Курс, который принадлежит этому преподавателю; иначе 403. */
    public Course getOwned(Long courseId, Long teacherId) {
        Course c = getById(courseId);
        if (c.getTeacherId() == null || !c.getTeacherId().equals(teacherId)) {
            throw new AccessDeniedException("Курс принадлежит другому преподавателю");
        }
        return c;
    }

    public Course createFromForm(CourseForm f, Long teacherId) {
        Course c = new Course();
        apply(c, f);
        c.setTeacherId(teacherId);
        return repository.save(c);
    }

    public Course updateFromForm(Long id, CourseForm f) {
        Course c = getById(id);
        apply(c, f);
        c.setTeacherId(f.getTeacherId());
        return repository.save(c);
    }

    private void apply(Course c, CourseForm f) {
        c.setTitle(f.getTitle().trim());
        c.setTheme(f.getTheme() == null || f.getTheme().isBlank() ? null : f.getTheme().trim());
        c.setDescription(f.getDescription() == null || f.getDescription().isBlank() ? null : f.getDescription().trim());
        c.setEnrollUntil(f.getEnrollUntil());
    }
}
