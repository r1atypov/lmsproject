package web;

import dto.LmsDtos.*;
import service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AssignmentController {
    private final AssignmentService assignmentService;

    @PostMapping("/lessons/{lessonId}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public Long createAssignment(
            @PathVariable Long lessonId,
            @RequestBody @Valid CreateAssignmentRequest request) {
        return assignmentService.createAssignment(lessonId, request).getId();
    }

    @PostMapping("/assignments/{id}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponseDto submitWork(
            @PathVariable Long id,
            @RequestBody @Valid SubmitAssignmentRequest request) {
        return SubmissionResponseDto.from(assignmentService.submitWork(id, request));
    }

    @PatchMapping("/submissions/{submissionId}/grade")
    public SubmissionResponseDto gradeSubmission(
            @PathVariable Long submissionId,
            @RequestBody @Valid GradeSubmissionRequest request) {
        return SubmissionResponseDto.from(assignmentService.gradeSubmission(submissionId, request));
    }

    @GetMapping("/users/{userId}/submissions")
    public List<SubmissionResponseDto> getStudentSubmissions(@PathVariable Long userId) {
        return assignmentService.getSubmissionsByStudent(userId).stream()
                .map(SubmissionResponseDto::from)
                .toList();
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<SubmissionResponseDto> getAssignmentSubmissions(@PathVariable Long id) {
        return assignmentService.getSubmissionsByAssignment(id).stream()
                .map(SubmissionResponseDto::from)
                .toList();
    }
}
