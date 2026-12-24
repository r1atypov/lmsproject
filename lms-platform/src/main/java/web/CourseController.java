package web;

import dto.LmsDtos.*;
import entity.Course;
import service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponseDto createCourse(@RequestBody @Valid CreateCourseRequest request) {
        Course course = courseService.createCourse(
                request.title(), request.description(), request.teacherId());
        return CourseResponseDto.from(course, false);
    }

    @GetMapping("/{id}")
    public CourseResponseDto getCourse(@PathVariable Long id) {
        Course course = courseService.getCourseWithStructure(id);
        return CourseResponseDto.from(course, true);
    }

    @PutMapping("/{id}")
    public CourseResponseDto updateCourse(
            @PathVariable Long id,
            @RequestBody @Valid UpdateCourseRequest request) {
        return CourseResponseDto.from(courseService.updateCourse(id, request), false);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
    }

    @PostMapping("/{id}/enroll")
    public ResponseEntity<String> enroll(@PathVariable Long id, @RequestParam Long userId) {
        courseService.enrollStudent(id, userId);
        return ResponseEntity.ok("Студент успешно записан на курс");
    }

    @DeleteMapping("/{id}/enroll")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenroll(@PathVariable Long id, @RequestParam Long userId) {
        courseService.unenrollStudent(id, userId);
    }
}
