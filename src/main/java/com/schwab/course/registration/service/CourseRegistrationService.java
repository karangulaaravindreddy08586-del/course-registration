package com.schwab.course.registration.service;

import com.schwab.course.registration.dto.DropEnrollmentResponse;
import com.schwab.course.registration.dto.EnrollemntResponse;
import com.schwab.course.registration.dto.EnrollmentRequest;
import com.schwab.course.registration.entity.Enrollment;
import com.schwab.course.registration.entity.Learner;
import com.schwab.course.registration.entity.WaitListEntry;
import com.schwab.course.registration.enums.WaitListStatus;
import com.schwab.course.registration.exception.EnrollmentNotFoundException;
import com.schwab.course.registration.repository.EnrollmentRepository;
import com.schwab.course.registration.repository.WaitListRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@AllArgsConstructor
public class CourseRegistrationService {

    private final EnrollmentRepository enrollmentRepository;
    private final WaitListRepository waitListRepository;

    private static final int COURSE_CAPACITY = 3;

    private static final Set<String> REQUIRED_PREREQUISITES =
            Set.of("JAVA", "SQL");

    public synchronized EnrollemntResponse enrolUser(
            EnrollmentRequest request) {

        if (request == null
                || request.getLearnerId() == null
                || request.getLearnerName() == null
                || request.getLearnerName().isBlank()
                || request.getCompletedPrerequisites() == null) {

            throw new IllegalArgumentException(
                    "Invalid enrollment request");
        }

        Long learnerId = request.getLearnerId();

        if (isAlreadyEnrolled(learnerId)) {
            throw new EnrollmentNotFoundException(
                    "Learner is already enrolled " +learnerId);
        }

        if (isAlreadyWaitlisted(learnerId)) {
            throw new EnrollmentNotFoundException(
                    "Learner is already waitlisted " +learnerId);
        }

        Learner learner = new Learner();

        learner.setLearnerId(learnerId);
        learner.setLearnerName(request.getLearnerName());

        if (isSeatAvailable()) {

            if (!isEligible(
                    request.getCompletedPrerequisites())) {

                throw new IllegalArgumentException(
                        "Required prerequisites are not completed");
            }

            createEnrollment(learner);

            return new EnrollemntResponse(
                    learnerId,
                    learner.getLearnerName(),
                    "ENROLLED",
                    "Learner enrolled successfully");
        }

        createWaitListEntry(
                learner,
                request.getCompletedPrerequisites());

        return new EnrollemntResponse(
                learnerId,
                learner.getLearnerName(),
                "WAITLISTED",
                "Course is full. Learner added to waitlist");
    }

    private Enrollment createEnrollment(Learner learner) {

        Enrollment enrollment = new Enrollment();

        enrollment.setEnrollmentId(UUID.randomUUID());
        enrollment.setLearner(learner);
        enrollment.setEnrolledAt(LocalDateTime.now());

        return enrollmentRepository.save(enrollment);
    }

    private WaitListEntry createWaitListEntry(
            Learner learner,
            Set<String> completedPrerequisites) {

        WaitListEntry entry = new WaitListEntry();

        entry.setWaitListEntryId(UUID.randomUUID());
        entry.setLearner(learner);
        entry.setJoinedAt(LocalDateTime.now());
        entry.setStatus(WaitListStatus.WAITING);
        entry.setCompletedPrerequisites(
                Set.copyOf(completedPrerequisites));

        return waitListRepository.save(entry);
    }

    private boolean isSeatAvailable() {

        return enrollmentRepository.count()
                < COURSE_CAPACITY;
    }

    private boolean isAlreadyEnrolled(Long learnerId) {

        return enrollmentRepository
                .findByLearnerId(learnerId)
                .isPresent();
    }

    private boolean isAlreadyWaitlisted(Long learnerId) {

        return waitListRepository
                .findWaitingByLearnerId(learnerId)
                .isPresent();
    }

    private boolean isEligible(
            Set<String> completedPrerequisites) {

        return completedPrerequisites != null
                && completedPrerequisites.containsAll(
                REQUIRED_PREREQUISITES);
    }

    public synchronized DropEnrollmentResponse dropEnrollment(
            Long learnerId) {

        if (!isAlreadyEnrolled(learnerId)) {
            throw new IllegalArgumentException(
                    "Learner is not enrolled: " + learnerId);
        }

        enrollmentRepository.deleteByLearnerId(learnerId);

        Long promotedLearnerId = promoteNextEligibleLearner();

        return new DropEnrollmentResponse(
                learnerId,
                promotedLearnerId,
                "Enrollment dropped successfully");
    }

    private Long promoteNextEligibleLearner() {

        if (!isSeatAvailable()) {
            return null;
        }

        for (WaitListEntry entry :
                waitListRepository.findAllWaiting()) {

            if (!isEligible(entry.getCompletedPrerequisites())) {

                waitListRepository.updateStatus(
                        entry.getWaitListEntryId(),
                        WaitListStatus.SKIPPED);

                continue;
            }

            createEnrollment(entry.getLearner());

            waitListRepository.updateStatus(
                    entry.getWaitListEntryId(),
                    WaitListStatus.PROMOTED);

            return entry.getLearner().getLearnerId();
        }

        return null;
    }

    public synchronized List<Enrollment> getEnrollments() {

        return enrollmentRepository.findAll();
    }

    public synchronized List<WaitListEntry> getWaitlistedEnrollments() {

        return waitListRepository.findAllWaiting();
    }


}
