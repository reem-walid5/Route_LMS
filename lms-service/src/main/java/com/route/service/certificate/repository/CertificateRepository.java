package com.route.service.certificate.repository;

import com.route.service.certificate.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CertificateRepository
        extends JpaRepository<Certificate, Long> {

    Optional<Certificate> findByVerificationCode(String verificationCode);

    boolean existsByStudentIdAndCohortId(Long studentId, Long cohortId);
}