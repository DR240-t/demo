package com.example.demo.service;

import com.example.demo.domain.Teacher;
import com.example.demo.domain.User;
import com.example.demo.dto.AccountForm;
import com.example.demo.dto.TeacherCreateForm;
import com.example.demo.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TeacherService {
    private final TeacherRepository repository;
    private final UserService userService;
    private final UserCleaner userCleaner;

    public TeacherService(TeacherRepository repository, UserService userService, UserCleaner userCleaner) {
        this.repository = repository;
        this.userService = userService;
        this.userCleaner = userCleaner;
    }

    public Iterable<Teacher> getAll() {
        return repository.findAll();
    }

    public Teacher getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Учитель не найден: " + id));
    }

    public boolean exists(Long id) {
        return id != null && repository.existsById(id);
    }

    public Teacher create(Teacher t) {
        return repository.save(t);
    }

    /** REST-обновление: связь с учётной записью не теряется. */
    public Teacher update(Teacher t) {
        if (t.getId() != null) {
            repository.findById(t.getId()).ifPresent(old -> t.setUserId(old.getUserId()));
        }
        return repository.save(t);
    }

    /** Обновление из формы админа: имя, фамилия, предмет. */
    public Teacher updateDetails(Long id, Teacher form) {
        Teacher t = getById(id);
        t.setFirstName(form.getFirstName().trim());
        t.setLastName(form.getLastName().trim());
        t.setSubject(form.getSubject().trim());
        return repository.save(t);
    }

    /** Преподаватель + учётная запись с ролью ROLE_TEACHER. */
    @Transactional
    public Teacher createWithAccount(TeacherCreateForm f) {
        User u = userService.createAccount(f.getUsername(), f.getEmail(), f.getPassword(), "ROLE_TEACHER");
        Teacher t = new Teacher();
        t.setFirstName(f.getFirstName().trim());
        t.setLastName(f.getLastName().trim());
        t.setSubject(f.getSubject().trim());
        t.setUserId(u.getId());
        return repository.save(t);
    }

    /** Создаёт учётную запись для уже существующего преподавателя (из ЛР2). */
    @Transactional
    public void attachAccount(Long teacherId, AccountForm f) {
        Teacher t = getById(teacherId);
        if (t.getUserId() != null) {
            throw new IllegalStateException("У преподавателя уже есть учётная запись");
        }
        User u = userService.createAccount(f.getUsername(), f.getEmail(), f.getPassword(), "ROLE_TEACHER");
        t.setUserId(u.getId());
        repository.save(t);
    }

    /** Удаляет преподавателя и его учётную запись (курсы остаются без преподавателя). */
    @Transactional
    public void delete(Long id) {
        Optional<Teacher> t = repository.findById(id);
        repository.deleteById(id);
        t.map(Teacher::getUserId).ifPresent(userCleaner::deleteUser);
    }

    public Optional<Teacher> findByUsername(String username) {
        return userService.findByUsername(username)
                .flatMap(u -> repository.findByUserId(u.getId()));
    }
}
