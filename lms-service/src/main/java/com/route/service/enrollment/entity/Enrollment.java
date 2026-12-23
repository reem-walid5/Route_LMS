package com.route.service.enrollment.entity;

import com.route.service.cohort.entity.Cohort;
import com.route.service.enrollment.enums.EnrollmentStatus;
import com.route.service.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "ENROLLMENTS",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"STUDENT_ID", "COHORT_ID"})
        }
)
@Getter
@Setter
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "STUDENT_ID", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "COHORT_ID", nullable = false)
    private Cohort cohort;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnrollmentStatus status = EnrollmentStatus.ACTIVE;

    @Column(nullable = false)
    private LocalDateTime enrolledAt = LocalDateTime.now();

    @Column(precision = 5, scale = 2)
    private BigDecimal finalGrade;
}