package repository;

import entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByLessonId(Long lessonId);

    @Query("SELECT a FROM Assignment a JOIN a.lesson l JOIN l.module m WHERE m.course.id = :courseId")
    List<Assignment> findByCourseId(@Param("courseId") Long courseId);
}