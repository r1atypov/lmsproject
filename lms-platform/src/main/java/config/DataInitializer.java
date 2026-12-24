package config;

import dto.LmsDtos.*;
import entity.*;
import entity.Module;
import repository.*;
import service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@Profile("!test")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final CourseService courseService;
    private final ContentService contentService;
    private final AssignmentService assignmentService;
    private final QuizService quizService;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;

        log.info("Начинаем начальное наполнение базы данных...");

        Category cat = new Category();
        cat.setName("Программирование");
        categoryRepository.save(cat);

        User teacher = userService.createUser(new CreateUserRequest(
                "Алексей Преподаватель", "teacher@lms.ru", Role.TEACHER, "Senior Java Developer"));
        User student1 = userService.createUser(new CreateUserRequest(
                "Иван Студент", "ivan@lms.ru", Role.STUDENT, "Изучаю Spring Boot"));
        User student2 = userService.createUser(new CreateUserRequest(
                "Мария Студентка", "maria@lms.ru", Role.STUDENT, "Backend-разработчик"));

        Course course = courseService.createCourse(
                "Основы Hibernate", "Полный курс по JPA, Hibernate и PostgreSQL", teacher.getId());

        Module mod1 = contentService.addModule(course.getId(), new CreateModuleRequest("Введение в ORM", 1));
        Lesson les1 = contentService.addLesson(mod1.getId(), new CreateLessonRequest(
                "Сущности и аннотации", "Текст урока про @Entity и @Table", "https://video.example"));
        contentService.addLesson(mod1.getId(), new CreateLessonRequest(
                "Первичные ключи", "Генерация ID в PostgreSQL", "https://video.example"));

        Module mod2 = contentService.addModule(course.getId(), new CreateModuleRequest("Связи и Lazy Loading", 2));
        contentService.addLesson(mod2.getId(), new CreateLessonRequest(
                "OneToMany и ManyToMany", "Разбор ленивой загрузки", "https://video.example"));

        Assignment hw = assignmentService.createAssignment(les1.getId(), new CreateAssignmentRequest(
                "Создать первую Entity", "Опишите класс User с полями id, name, email",
                LocalDateTime.now().plusDays(7), 100));

        courseService.enrollStudent(course.getId(), student1.getId());
        courseService.enrollStudent(course.getId(), student2.getId());

        Submission sub = assignmentService.submitWork(hw.getId(), new SubmitAssignmentRequest(
                student1.getId(), "https://github.com"));
        assignmentService.gradeSubmission(sub.getId(), new GradeSubmissionRequest(95, "Отличная работа!"));

        Quiz quiz = quizService.createQuiz(mod2.getId(), new CreateQuizRequest(
                "Тест по связям JPA", 15, List.of(
                new CreateQuizRequest.QuestionDto(
                        "Какой тип загрузки по умолчанию у @OneToMany?",
                        QuestionType.SINGLE_CHOICE,
                        List.of(
                                new CreateQuizRequest.OptionDto("LAZY", true),
                                new CreateQuizRequest.OptionDto("EAGER", false)
                        )
                )
        )));

        Long qId = quiz.getQuestions().get(0).getId();
        Long correctOptId = quiz.getQuestions().get(0).getOptions().get(0).getId();
        quizService.takeQuiz(student1.getId(), quiz.getId(), Map.of(qId, correctOptId));

        log.info("Наполнение БД успешно завершено!");
    }
}
