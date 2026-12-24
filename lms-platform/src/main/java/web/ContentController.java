package web;

import dto.LmsDtos.*;
import entity.Lesson;
import entity.Module;
import service.ContentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ContentController {
    private final ContentService contentService;

    @PostMapping("/courses/{courseId}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponseDto.ModuleShortDto addModule(
            @PathVariable Long courseId,
            @RequestBody @Valid CreateModuleRequest request) {
        Module m = contentService.addModule(courseId, request);
        return new CourseResponseDto.ModuleShortDto(m.getId(), m.getTitle(), m.getOrderIndex());
    }

    @PostMapping("/modules/{moduleId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public Long addLesson(
            @PathVariable Long moduleId,
            @RequestBody @Valid CreateLessonRequest request) {
        Lesson lesson = contentService.addLesson(moduleId, request);
        return lesson.getId();
    }
}
