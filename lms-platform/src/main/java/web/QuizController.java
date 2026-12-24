package web;

import dto.LmsDtos.*;
import service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizController {
    private final QuizService quizService;

    @PostMapping("/modules/{moduleId}/quiz")
    @ResponseStatus(HttpStatus.CREATED)
    public Long createQuiz(
            @PathVariable Long moduleId,
            @RequestBody @Valid CreateQuizRequest request) {
        return quizService.createQuiz(moduleId, request).getId();
    }

    @PostMapping("/quizzes/{id}/take")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResultDto takeQuiz(
            @PathVariable Long id,
            @RequestBody @Valid TakeQuizRequest request) {
        return QuizResultDto.from(quizService.takeQuiz(request.studentId(), id, request.answers()));
    }

    @GetMapping("/users/{userId}/quiz-results")
    public List<QuizResultDto> getStudentQuizResults(@PathVariable Long userId) {
        return quizService.getResultsByStudent(userId).stream()
                .map(QuizResultDto::from)
                .toList();
    }
}
