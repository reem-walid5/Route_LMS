
package com.route.service.course.entity;

import com.route.service.lesson.entity.Lesson;
import com.route.service.tag.entity.Tag;
import com.route.service.user.entity.User;
import com.route.service.course.enums.CourseLevel;
import com.route.service.course.enums.CourseStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "COURSES")
@Getter
@Setter
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "TITLE", nullable = false, unique = true, length = 150)
    private String title;

    @Lob
    @Column(name = "DESCRIPTION")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "COURSE_LEVEL", nullable = false)
    private CourseLevel level;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false)
    private CourseStatus status = CourseStatus.DRAFT;

    @ManyToOne
    @JoinColumn(name = "INSTRUCTOR_ID", nullable = false)
    private User instructor;

    @ManyToOne
    @JoinColumn(name = "PREREQUISITE_ID")
    private Course prerequisite;

    @ManyToMany
    @JoinTable(
            name = "COURSE_TAGS",
            joinColumns = @JoinColumn(name = "COURSE_ID"),
            inverseJoinColumns = @JoinColumn(name = "TAG_ID")
    )
    private Set<Tag> tags;

    @OneToMany(mappedBy = "course")
    @OrderBy("orderIndex ASC")
    private List<Lesson> lessons;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
}


