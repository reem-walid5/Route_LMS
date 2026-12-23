package com.route.service.cohort.repository;

import com.route.service.cohort.entity.Cohort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface CohortRepository extends JpaRepository<Cohort,Long> {

}
