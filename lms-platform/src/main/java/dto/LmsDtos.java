package dto;

import entity.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class LmsDtos {

    public record CreateUserRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotNull Role role,
            String bio
    ) {}

    public record CreateCourseRequest(
            @NotBlank String title,
            String description,
            @NotNull Long teacherId
    ) {}

    public record UpdateCourseRequest(
            String title,
            String description,
            Long teacherId
    ) {}

    public record CreateModuleRequest(
            @NotBlank String title,
            Integer orderIndex
    ) {}

    public record CreateLessonRequest(
            @NotBlank String title,
            String content,
            String videoUrl
    ) {}

    public record CreateAssignmentRequest(
            @NotBlank String title,
            String description,
            LocalDateTime dueDate,
            Integer maxScore
    ) {}

    public record SubmitAssignmentRequest(
            @NotNull Long studentId,
            @NotBlank String content
    ) {}

    public record GradeSubmissionRequest(
            @NotNull @Min(0) Integer score,
            String feedback
    ) {}

    public record CreateQuizRequest(
            @NotBlank String title,
            Integer timeLimitMinutes,
            @NotEmpty List<QuestionDto> questions
    ) {
        public record QuestionDto(
                @NotBlank String text,
                QuestionType type,
                @NotEmpty List<OptionDto> options
        ) {}
        public record OptionDto(
                @NotBlank String text,
                boolean isCorrect
        ) {}
    }

    public record TakeQuizRequest(
            @NotNull Long studentId,
            @NotEmpty Map<Long, Long> answers
    ) {}

    public record CourseResponseDto(
            Long id,
            String title,
            String description,
            List<ModuleShortDto> modules
    ) {
        public record ModuleShortDto(Long id, String title, Integer orderIndex) {}

        public static CourseResponseDto from(Course course, boolean includeModules) {
            List<ModuleShortDto> moduleDtos = includeModules
                    ? course.getModules().stream()
                    .map(m -> new ModuleShortDto(m.getId(), m.getTitle(), m.getOrderIndex()))
                    .toList()
                    : List.of();
            return new CourseResponseDto(course.getId(), course.getTitle(), course.getDescription(), moduleDtos);
        }
    }

    public record AssignmentShortDto(
            Long id,
            Long lessonId,
            String title,
            String description,
            LocalDateTime dueDate,
            Integer maxScore
    ) {
        public static AssignmentShortDto from(Assignment a) {
            return new AssignmentShortDto(
                    a.getId(), a.getLesson().getId(), a.getTitle(),
                    a.getDescription(), a.getDueDate(), a.getMaxScore()
            );
        }
    }

    public record SubmissionResponseDto(
            Long id,
            Long assignmentId,
            Long studentId,
            String content,
            Integer score,
            String feedback,
            LocalDateTime submittedAt
    ) {
        public static SubmissionResponseDto from(Submission s) {
            return new SubmissionResponseDto(
                    s.getId(), s.getAssignment().getId(), s.getStudent().getId(),
                    s.getContent(), s.getScore(), s.getFeedback(), s.getSubmittedAt()
            );
        }
    }

    public record QuizResultDto(
            Long id,
            Long quizId,
            Long studentId,
            Integer score,
            LocalDateTime takenAt
    ) {
        public static QuizResultDto from(QuizSubmission qs) {
            return new QuizResultDto(
                    qs.getId(), qs.getQuiz().getId(), qs.getStudent().getId(),
                    qs.getScore(), qs.getTakenAt()
            );
        }
    }
}
