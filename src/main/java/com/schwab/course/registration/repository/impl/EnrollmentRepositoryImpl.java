package com.schwab.course.registration.repository.impl;

import com.schwab.course.registration.entity.Enrollment;
import com.schwab.course.registration.repository.EnrollmentRepository;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class EnrollmentRepositoryImpl implements EnrollmentRepository {
    private final Map<Long, Enrollment> enrollmentMap =
            new LinkedHashMap<>();

    @Override
    public Enrollment save(Enrollment enrollment) {

        Long learnerId =
                enrollment.getLearner().getLearnerId();

        if (enrollmentMap.containsKey(learnerId)) {
            throw new IllegalStateException(
                    "Learner is already enrolled");
        }

        enrollmentMap.put(learnerId, enrollment);

        return enrollment;
    }

    @Override
    public Optional<Enrollment> findByLearnerId(
            Long learnerId) {

        return Optional.ofNullable(
                enrollmentMap.get(learnerId));
    }

    @Override
    public List<Enrollment> findAll() {

        return List.copyOf(enrollmentMap.values());
    }

    @Override
    public void deleteByLearnerId(Long learnerId) {

        enrollmentMap.remove(learnerId);
    }

    @Override
    public long count() {

        return enrollmentMap.size();
    }
}
