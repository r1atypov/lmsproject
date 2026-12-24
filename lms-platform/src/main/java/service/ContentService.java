package service;

import dto.LmsDtos.*;
import entity.*;
import entity.Module;
import repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContentService {
    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;

    @Transactional
    public Module addModule(Long courseId, CreateModuleRequest req) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Курс не найден"));

        Module module = new Module();
        module.setCourse(course);
        module.setTitle(req.title());
        module.setOrderIndex(req.orderIndex() != null ? req.orderIndex() : course.getModules().size() + 1);

        log.info("Добавлен модуль '{}' в курс id={}", req.title(), courseId);
        return moduleRepository.save(module);
    }

    @Transactional
    public Lesson addLesson(Long moduleId, CreateLessonRequest req) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new EntityNotFoundException("Модуль не найден"));

        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle(req.title());
        lesson.setContent(req.content());
        lesson.setVideoUrl(req.videoUrl());

        log.info("Добавлен урок '{}' в модуль id={}", req.title(), moduleId);
        return lessonRepository.save(lesson);
    }
}
