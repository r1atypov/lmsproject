package entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lesson_attachments")
@Getter @Setter @NoArgsConstructor
public class LessonAttachment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String fileUrl;
}
