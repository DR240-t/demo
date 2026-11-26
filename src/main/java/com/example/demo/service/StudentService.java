package com.example.demo.service;

import com.example.demo.domain.Student;
import com.example.demo.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final UserCleaner userCleaner;

    public StudentService(StudentRepository repository, UserCleaner userCleaner) {
        this.repository = repository;
        this.userCleaner = userCleaner;
    }

    public Iterable<Student> getAll() {
        return repository.findAll();
    }

    public Student getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Студент не найден: " + id));
    }

    public Student create(Student s) {
        return repository.save(s);
    }

    /** REST-обновление: связь с учётной записью не теряется. */
    public Student update(Student s) {
        if (s.getId() != null) {
            repository.findById(s.getId()).ifPresent(old -> s.setUserId(old.getUserId()));
        }
        return repository.save(s);
    }

    /** Обновление из формы админа: меняются только имя, фамилия и email. */
    public Student updateDetails(Long id, Student form) {
        Student s = getById(id);
        s.setFirstName(form.getFirstName().trim());
        s.setLastName(form.getLastName().trim());
        s.setEmail(form.getEmail().trim());
        return repository.save(s);
    }

    /** Удаляет студента (его записи удаляются каскадом в БД) вместе с его учётной записью. */
    @Transactional
    public void delete(Long id) {
        Optional<Student> s = repository.findById(id);
        repository.deleteById(id);
        s.map(Student::getUserId).ifPresent(userCleaner::deleteUser);
    }

    public boolean emailExists(String email) {
        return repository.existsByEmail(email);
    }

    /** true, если email занят другим студентом (не тем, у которого id = selfId). */
    public boolean emailTakenByOther(String email, Long selfId) {
        return repository.findByEmail(email.trim())
                .map(other -> !other.getId().equals(selfId))
                .orElse(false);
    }

    public Optional<Student> findByUserId(Long userId) {
        return repository.findByUserId(userId);
    }

    /**
     * Создаёт профиль студента для нового пользователя.
     * Если админ раньше уже завёл студента с таким email (без учётной записи), профиль привязывается к нему.
     */
    public Student createProfile(Long userId, String firstName, String lastName, String email) {
        Optional<Student> existing = repository.findByEmail(email);
        if (existing.isPresent()) {
            Student s = existing.get();
            if (s.getUserId() != null) {
                throw new IllegalStateException("Студент с таким email уже привязан к другой учётной записи");
            }
            s.setUserId(userId);
            return repository.save(s);
        }
        Student s = new Student();
        s.setFirstName(firstName);
        s.setLastName(lastName);
        s.setEmail(email);
        s.setUserId(userId);
        return repository.save(s);
    }
}
