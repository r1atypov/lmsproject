package service;

import dto.LmsDtos.CreateQuizRequest;
import entity.*;
import entity.Module;
import repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuizService {
    private final ModuleRepository moduleRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;

    @Transactional
    public Quiz createQuiz(Long moduleId, CreateQuizRequest req) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new EntityNotFoundException("Модуль не найден"));

        Quiz quiz = new Quiz();
        quiz.setModule(module);
        quiz.setTitle(req.title());
        quiz.setTimeLimitMinutes(req.timeLimitMinutes());

        for (CreateQuizRequest.QuestionDto qDto : req.questions()) {
            Question question = new Question();
            question.setQuiz(quiz);
            question.setText(qDto.text());
            question.setType(qDto.type() != null ? qDto.type() : QuestionType.SINGLE_CHOICE);

            for (CreateQuizRequest.OptionDto oDto : qDto.options()) {
                AnswerOption option = new AnswerOption();
                option.setQuestion(question);
                option.setText(oDto.text());
                option.setCorrect(oDto.isCorrect());
                question.getOptions().add(option);
            }
            quiz.getQuestions().add(question);
        }

        return quizRepository.save(quiz);
    }

    @Transactional
    public QuizSubmission takeQuiz(Long studentId, Long quizId, Map<Long, Long> answers) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Студент не найден"));
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new EntityNotFoundException("Тест не найден"));

        int correctCount = 0;
        for (Question question : quiz.getQuestions()) {
            Long selectedOptionId = answers.get(question.getId());
            if (selectedOptionId != null) {
                boolean isRight = question.getOptions().stream()
                        .anyMatch(opt -> opt.getId().equals(selectedOptionId) && opt.isCorrect());
                if (isRight) correctCount++;
            }
        }

        int totalQuestions = quiz.getQuestions().size();
        int scorePercent = totalQuestions == 0 ? 0 : (correctCount * 100) / totalQuestions;

        QuizSubmission submission = new QuizSubmission();
        submission.setQuiz(quiz);
        submission.setStudent(student);
        submission.setScore(scorePercent);
        submission.setTakenAt(LocalDateTime.now());
        return quizSubmissionRepository.save(submission);
    }

    @Transactional(readOnly = true)
    public List<QuizSubmission> getResultsByStudent(Long studentId) {
        return quizSubmissionRepository.findByStudentId(studentId);
    }
}