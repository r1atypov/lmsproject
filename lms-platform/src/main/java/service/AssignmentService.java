package service;

import dto.*;
import entity.*;
import repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentService {
    private final LessonRepository lessonRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;

    @Transactional
    public Assignment createAssignment(Long lessonId, CreateAssignmentRequest req) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Урок не найден"));

        Assignment assignment = new Assignment();
        assignment.setLesson(lesson);
        assignment.setTitle(req.title());
        assignment.setDescription(req.description());
        assignment.setDueDate(req.dueDate());
        assignment.setMaxScore(req.maxScore() != null ? req.maxScore() : 100);

        log.info("Создано задание '{}' к уроку id={}", req.title(), lessonId);
        return assignmentRepository.save(assignment);
    }

    @Transactional
    public Submission submitWork(Long assignmentId, SubmitAssignmentRequest req) {
        if (submissionRepository.existsByStudentIdAndAssignmentId(req.studentId(), assignmentId)) {
            throw new IllegalStateException("Студент уже отправил решение по этому заданию");
        }
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new EntityNotFoundException("Задание не найдено"));
        User student = userRepository.findById(req.studentId())
                .orElseThrow(() -> new EntityNotFoundException("Студент не найден"));

        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setContent(req.content());

        log.info("Студент id={} сдал задание id={}", req.studentId(), assignmentId);
        return submissionRepository.save(submission);
    }

    @Transactional
    public Submission gradeSubmission(Long submissionId, GradeSubmissionRequest req) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new EntityNotFoundException("Решение не найдено"));

        if (req.score() > submission.getAssignment().getMaxScore()) {
            throw new IllegalArgumentException("Оценка превышает максимальный балл за задание");
        }
        submission.setScore(req.score());
        submission.setFeedback(req.feedback());

        log.info("Выставлена оценка {} для решения id={}", req.score(), submissionId);
        return submissionRepository.save(submission);
    }

    @Transactional(readOnly = true)
    public List<Assignment> getAssignmentsForStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream()
                .flatMap(enrollment -> assignmentRepository.findByCourseId(enrollment.getCourse().getId()).stream())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Submission> getSubmissionsByStudent(Long studentId) {
        return submissionRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<Submission> getSubmissionsByAssignment(Long assignmentId) {
        return submissionRepository.findByAssignmentId(assignmentId);
    }
}
