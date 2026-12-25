package com.schwab.course.registration.repository;

import com.schwab.course.registration.entity.Enrollment;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository {
    Enrollment save(Enrollment enrollment);
    Optional<Enrollment> findByLearnerId(Long learnerId);
    List<Enrollment> findAll();
    void deleteByLearnerId(Long learnerId);
    long count();
}
