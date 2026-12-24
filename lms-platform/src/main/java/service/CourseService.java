package service;

import dto.LmsDtos.UpdateCourseRequest;
import entity.*;
import repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public Course createCourse(String title, String description, Long teacherId) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new EntityNotFoundException("Преподаватель не найден"));
        if (teacher.getRole() != Role.TEACHER) {
            throw new IllegalArgumentException("Только преподаватель может создавать курсы");
        }
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setTeacher(teacher);
        log.info("Создание курса '{}' преподавателем id={}", title, teacherId);
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long courseId, UpdateCourseRequest req) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Курс не найден"));

        if (req.title() != null) course.setTitle(req.title());
        if (req.description() != null) course.setDescription(req.description());
        if (req.teacherId() != null) {
            User newTeacher = userRepository.findById(req.teacherId())
                    .orElseThrow(() -> new EntityNotFoundException("Преподаватель не найден"));
            if (newTeacher.getRole() != Role.TEACHER) {
                throw new IllegalArgumentException("Назначенный пользователь не является преподавателем");
            }
            course.setTeacher(newTeacher);
        }
        log.info("Обновлён курс id={}", courseId);
        return courseRepository.save(course);
    }

    @Transactional
    public void deleteCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new EntityNotFoundException("Курс не найден");
        }
        courseRepository.deleteById(courseId);
        log.info("Удалён курс id={}", courseId);
    }

    @Transactional
    public Enrollment enrollStudent(Long courseId, Long studentId) {
        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new IllegalStateException("Студент уже записан на этот курс");
        }
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Курс не найден"));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Студент не найден"));

        Enrollment enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setStudent(student);
        log.info("Студент id={} записан на курс id={}", studentId, courseId);
        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public void unenrollStudent(Long courseId, Long studentId) {
        Enrollment enrollment = enrollmentRepository.findByCourseId(courseId).stream()
                .filter(e -> e.getStudent().getId().equals(studentId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Запись студента на курс не найдена"));
        enrollmentRepository.delete(enrollment);
        log.info("Студент id={} отписан от курса id={}", studentId, courseId);
    }

    @Transactional(readOnly = true)
    public Course getCourseLazy(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Курс не найден"));
    }

    @Transactional(readOnly = true)
    public Course getCourseWithStructure(Long courseId) {
        return courseRepository.findByIdWithModules(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Курс не найден"));
    }
}
