package com.route.service.cohort.entity;

import com.route.service.cohort.enums.CohortStatus;
import com.route.service.course.entity.Course;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "COHORTS")
@Getter
@Setter
public class Cohort {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "COURSE_ID", nullable = false)
    private Course course;

    @Column(name = "NAME", nullable = false)
    private String name;

    @Column(name = "START_DATE", nullable = false)
    private LocalDate startDate;

    @Column(name = "END_DATE", nullable = false)
    private LocalDate endDate;

    @Column(name = "CAPACITY", nullable = false)
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false)
    private CohortStatus status = CohortStatus.OPEN;
}
