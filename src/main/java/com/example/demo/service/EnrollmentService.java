package com.example.demo.service;

import com.example.demo.domain.Course;
import com.example.demo.domain.Enrollment;
import com.example.demo.domain.Grade;
import com.example.demo.domain.Student;
import com.example.demo.dto.EnrollmentRow;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.GradeRepository;
import com.example.demo.repository.StudentRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EnrollmentService {

    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_PASSED = "passed";

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final GradeRepository gradeRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             CourseRepository courseRepository,
                             GradeRepository gradeRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.gradeRepository = gradeRepository;
    }

    public Iterable<Enrollment> getAll() {
        return enrollmentRepository.findAll();
    }

    public Enrollment getById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Запись не найдена: " + id));
    }

    public Enrollment create(Enrollment e) {
        return enrollmentRepository.save(e);
    }

    public Enrollment update(Enrollment e) {
        return enrollmentRepository.save(e);
    }

    public void delete(Long id) {
        enrollmentRepository.deleteById(id);
    }

    /** Запись студента на курс: курс должен существовать, запись открыта, дубликаты запрещены. */
    public Enrollment enrollStudent(Long studentId, Long courseId) {
        studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Студент не найден: " + studentId));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Курс не найден: " + courseId));

        LocalDate until = course.getEnrollUntil();
        if (until != null && LocalDate.now().isAfter(until)) {
            throw new RuntimeException("Запись на этот курс закрыта (последний день записи: " + until + ")");
        }

        boolean alreadyEnrolled = enrollmentRepository.findByStudentId(studentId)
                .stream()
                .anyMatch(e -> e.getCourseId().equals(courseId));

        if (alreadyEnrolled) {
            throw new RuntimeException("Студент уже записан на этот курс");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudentId(studentId);
        enrollment.setCourseId(courseId);
        enrollment.setEnrollDate(LocalDate.now());
        enrollment.setStatus(STATUS_ACTIVE);

        return enrollmentRepository.save(enrollment);
    }

    public List<Enrollment> getByStudentId(Long studentId) {
        studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Студент не найден: " + studentId));

        return enrollmentRepository.findByStudentId(studentId);
    }

    public List<Course> getRecommendations(Long studentId, Long courseId) {
        Course enrolledCourse = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Курс не найден"));

        if (enrolledCourse.getTheme() == null || enrolledCourse.getTheme().isBlank()) {
            return List.of();
        }

        List<Course> sameThemeCourses = new ArrayList<>(courseRepository.findByTheme(enrolledCourse.getTheme()));

        sameThemeCourses.removeIf(c -> c.getId().equals(courseId));

        List<Long> alreadyEnrolledCourseIds = enrollmentRepository.findByStudentId(studentId)
                .stream()
                .map(Enrollment::getCourseId)
                .toList();

        sameThemeCourses.removeIf(c -> alreadyEnrolledCourseIds.contains(c.getId()));
        // закрытые для записи курсы не рекомендуем
        LocalDate today = LocalDate.now();
        sameThemeCourses.removeIf(c -> c.getEnrollUntil() != null && today.isAfter(c.getEnrollUntil()));

        return sameThemeCourses;
    }

    // ---------- оценки (архив) ----------

    /** Преподаватель ставит оценку: запись переходит active -> passed, оценка попадает в архив (grades). */
    @Transactional
    public void gradeByTeacher(Long teacherId, Long enrollmentId, int value) {
        Enrollment e = getById(enrollmentId);
        Course c = courseRepository.findById(e.getCourseId())
                .orElseThrow(() -> new RuntimeException("Курс не найден: " + e.getCourseId()));

        if (c.getTeacherId() == null || !c.getTeacherId().equals(teacherId)) {
            throw new AccessDeniedException("Курс принадлежит другому преподавателю");
        }
        if (!STATUS_ACTIVE.equals(e.getStatus())) {
            throw new IllegalStateException("Оценка по этой записи уже выставлена");
        }
        if (value < 1 || value > 10) {
            throw new IllegalArgumentException("Оценка должна быть от 1 до 10");
        }

        Grade g = new Grade();
        g.setEnrollmentId(enrollmentId);
        g.setGrade(value);
        g.setFinishDate(LocalDate.now());
        gradeRepository.save(g);

        e.setStatus(STATUS_PASSED);
        enrollmentRepository.save(e);
    }

    /** Админ меняет статус/оценку записи. passed требует оценку; active удаляет оценку из архива. */
    @Transactional
    public void adminUpdate(Long enrollmentId, String status, Integer grade) {
        Enrollment e = getById(enrollmentId);
        Optional<Grade> existing = gradeRepository.findByEnrollmentId(enrollmentId);

        if (STATUS_PASSED.equals(status)) {
            if (grade == null) {
                throw new IllegalArgumentException("Для статуса passed нужна оценка");
            }
            Grade g = existing.orElseGet(Grade::new);
            g.setEnrollmentId(enrollmentId);
            g.setGrade(grade);
            if (g.getFinishDate() == null) {
                g.setFinishDate(LocalDate.now());
            }
            gradeRepository.save(g);
        } else if (STATUS_ACTIVE.equals(status)) {
            existing.ifPresent(g -> gradeRepository.deleteById(g.getId()));
        } else {
            throw new IllegalArgumentException("Неизвестный статус: " + status);
        }
        e.setStatus(status);
        enrollmentRepository.save(e);
    }

    public Optional<Grade> getGrade(Long enrollmentId) {
        return gradeRepository.findByEnrollmentId(enrollmentId);
    }

    // ---------- строки для отображения ----------

    public List<EnrollmentRow> rowsAll() {
        return toRows(enrollmentRepository.findAll());
    }

    public List<EnrollmentRow> rowsForCourse(Long courseId) {
        return toRows(enrollmentRepository.findByCourseId(courseId));
    }

    public List<EnrollmentRow> rowsForStudent(Long studentId) {
        return toRows(enrollmentRepository.findByStudentId(studentId));
    }

    private List<EnrollmentRow> toRows(Iterable<Enrollment> enrollments) {
        Map<Long, Student> students = new HashMap<>();
        studentRepository.findAll().forEach(s -> students.put(s.getId(), s));
        Map<Long, Course> courses = new HashMap<>();
        courseRepository.findAll().forEach(c -> courses.put(c.getId(), c));
        Map<Long, Grade> grades = new HashMap<>();
        gradeRepository.findAll().forEach(g -> grades.put(g.getEnrollmentId(), g));

        List<EnrollmentRow> rows = new ArrayList<>();
        for (Enrollment e : enrollments) {
            EnrollmentRow r = new EnrollmentRow();
            r.setId(e.getId());
            r.setStudentId(e.getStudentId());
            Student s = students.get(e.getStudentId());
            r.setStudentName(s == null ? "—" : s.getLastName() + " " + s.getFirstName());
            r.setCourseId(e.getCourseId());
            Course c = courses.get(e.getCourseId());
            r.setCourseTitle(c == null ? "—" : c.getTitle());
            r.setEnrollDate(e.getEnrollDate());
            r.setStatus(e.getStatus());
            Grade g = grades.get(e.getId());
            if (g != null) {
                r.setGrade(g.getGrade());
                r.setFinishDate(g.getFinishDate());
            }
            rows.add(r);
        }
        rows.sort((a, b) -> Long.compare(a.getId(), b.getId()));
        return rows;
    }
}
