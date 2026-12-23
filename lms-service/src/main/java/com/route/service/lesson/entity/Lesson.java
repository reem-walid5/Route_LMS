package com.route.service.lesson.entity;


import com.route.service.course.entity.Course;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "LESSONS")
public class Lesson {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "COURSE_ID" ,  nullable = false)
    private Course course;

    @Column(name = "TITLE" , nullable = false)
    private String lessonTitle;

    @Lob
    @Column(name = "CONTENT" , nullable = false)
    private String  content;

    @Column(name = "ORDER_INDEX", nullable = false)
    private Integer orderIndex;

    @Column(name = "DURATION_MINUTES", nullable = false)
    private Integer durationMinutes;
}
