package com.example.demo.repository;

import com.example.demo.domain.Course;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends CrudRepository<Course, Long> {
    List<Course> findByTheme(String theme);

    List<Course> findByTeacherId(Long teacherId);
}
