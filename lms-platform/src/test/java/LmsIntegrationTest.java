import dto.LmsDtos.*;
import entity.*;
import entity.Module;
import repository.*;
import service.*;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class LmsIntegrationTest {

    @Autowired private UserService userService;
    @Autowired private CourseService courseService;
    @Autowired private ContentService contentService;
    @Autowired private AssignmentService assignmentService;
    @Autowired private QuizService quizService;

    @Autowired private CourseRepository courseRepository;
    @Autowired private ModuleRepository moduleRepository;
    @Autowired private LessonRepository lessonRepository;
    @Autowired private EnrollmentRepository enrollmentRepository;
    @Autowired private CourseReviewRepository reviewRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void testFullPlatformWorkflowCrudAndLazyLoading() {
        User teacher = userService.createUser(new CreateUserRequest(
                "Преподаватель Тест", "t@test.ru", Role.TEACHER, "Опыт 10 лет"));
        User student = userService.createUser(new CreateUserRequest(
                "Студент Тест", "s@test.ru", Role.STUDENT, null));

        assertNotNull(teacher.getId());
        assertNotNull(teacher.getProfile().getId());

        Course course = courseService.createCourse(
                "Spring & Hibernate", "Базовый курс", teacher.getId());
        Module mod1 = contentService.addModule(course.getId(), new CreateModuleRequest("Модуль 1", 1));
        Lesson lesson1 = contentService.addLesson(mod1.getId(), new CreateLessonRequest(
                "Урок 1", "Контент урока", null));

        Course lazyCourse = courseService.getCourseLazy(course.getId());
        assertThrows(LazyInitializationException.class, () -> lazyCourse.getModules().size());

        Course eagerCourse = courseService.getCourseWithStructure(course.getId());
        assertEquals(1, eagerCourse.getModules().size());

        Course updated = courseService.updateCourse(
                course.getId(), new UpdateCourseRequest("Spring & Hibernate PRO", "Обновлено", null));
        assertEquals("Spring & Hibernate PRO", updated.getTitle());

        Enrollment enrollment = courseService.enrollStudent(course.getId(), student.getId());
        assertNotNull(enrollment.getId());
        assertThrows(IllegalStateException.class, () ->
                courseService.enrollStudent(course.getId(), student.getId()));

        Assignment hw = assignmentService.createAssignment(lesson1.getId(), new CreateAssignmentRequest(
                "ДЗ 1", "Сделать проект", LocalDateTime.now().plusDays(3), 100));

        assertEquals(1, assignmentService.getAssignmentsForStudent(student.getId()).size());

        Submission sub = assignmentService.submitWork(hw.getId(), new SubmitAssignmentRequest(
                student.getId(), "Решение студента"));
        assertThrows(IllegalStateException.class, () ->
                assignmentService.submitWork(hw.getId(), new SubmitAssignmentRequest(student.getId(), "Дубль")));

        Submission graded = assignmentService.gradeSubmission(sub.getId(), new GradeSubmissionRequest(90, "Хорошо"));
        assertEquals(90, graded.getScore());

        Quiz quiz = quizService.createQuiz(mod1.getId(), new CreateQuizRequest(
                "Квиз 1", 10, List.of(
                new CreateQuizRequest.QuestionDto("2 + 2 = ?", QuestionType.SINGLE_CHOICE, List.of(
                        new CreateQuizRequest.OptionDto("4", true),
                        new CreateQuizRequest.OptionDto("5", false)
                ))
        )));

        Question q = quiz.getQuestions().get(0);
        Long rightOptionId = q.getOptions().stream().filter(AnswerOption::isCorrect).findFirst().get().getId();

        QuizSubmission quizResult = quizService.takeQuiz(
                student.getId(), quiz.getId(), Map.of(q.getId(), rightOptionId));
        assertEquals(100, quizResult.getScore());

        CourseReview review = new CourseReview();
        review.setCourse(updated);
        review.setStudent(student);
        review.setRating(5);
        review.setComment("Отличный курс!");
        reviewRepository.save(review);
        assertEquals(1, reviewRepository.findByCourseId(course.getId()).size());

        reviewRepository.deleteAll();
        courseService.deleteCourse(course.getId());

        assertFalse(courseRepository.existsById(course.getId()));
        assertEquals(0, moduleRepository.count());
        assertEquals(0, lessonRepository.count());
        assertEquals(0, enrollmentRepository.count());
        assertTrue(userRepository.existsById(student.getId()));
    }
}