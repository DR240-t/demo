package com.example.demo.repository;

import com.example.demo.domain.Student;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends CrudRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);

    Optional<Student> findByEmail(String email);

    boolean existsByEmail(String email);
}
