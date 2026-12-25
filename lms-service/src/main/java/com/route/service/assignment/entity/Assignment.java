package com.route.service.assignment.entity;


import com.route.service.assignment.enums.LatePolicy;
import com.route.service.cohort.entity.Cohort;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "ASSIGNMENTS")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "COHORT_ID", nullable = false)
    private Cohort cohort;

    @Column(name = "TITLE", nullable = false)
    private String title;

    @Column(name = "DESCRIPTION", nullable = false, columnDefinition = "CLOB")
    private String description;

    @Column(name = "MAX_SCORE", nullable = false)
    private Integer maxScore;

    @Column(name = "DUE_AT", nullable = false)
    private LocalDateTime dueAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "LATE_POLICY", nullable = false)
    private LatePolicy latePolicy;

    @Column(name = "PENALTY_PERCENT")
    private Integer penaltyPercent;
}
