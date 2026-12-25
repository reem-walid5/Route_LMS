
package com.route.service.certificate.entity;

import com.route.service.cohort.entity.Cohort;
import com.route.service.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "CERTIFICATES",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "UK_CERTIFICATE_VERIFICATION_CODE",
                        columnNames = "VERIFICATION_CODE"
                ),
                @UniqueConstraint(
                        name = "UK_CERTIFICATE_STUDENT_COHORT",
                        columnNames = {"STUDENT_ID", "COHORT_ID"}
                )
        }
)
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "STUDENT_ID", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "COHORT_ID", nullable = false)
    private Cohort cohort;

    @Column(name = "FINAL_GRADE", nullable = false, precision = 5, scale = 2)
    private BigDecimal finalGrade;

    @Column(
            name = "VERIFICATION_CODE",
            nullable = false,
            unique = true,
            length = 100
    )
    private String verificationCode;

    @Column(name = "ISSUED_AT", nullable = false)
    private LocalDateTime issuedAt;
}
