package com.schwab.course.registration.service;

import com.schwab.course.registration.dto.*;
import com.schwab.course.registration.enums.WaitListStatus;
import com.schwab.course.registration.exception
        .EnrollmentNotFoundException;
import com.schwab.course.registration.repository.impl.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

public class CourseRegistrationServiceTest {

    private CourseRegistrationService service;

    private EnrollmentRepositoryImpl enrollmentRepository;

    private WaitListRepositoryImpl waitListRepository;

    @BeforeEach
    void setUp() {

        enrollmentRepository =
                new EnrollmentRepositoryImpl();

        waitListRepository =
                new WaitListRepositoryImpl();

        service = new CourseRegistrationService(
                enrollmentRepository,
                waitListRepository);
    }

    private EnrollmentRequest eligibleLearner(Long id) {

        return new EnrollmentRequest(
                id,
                "Learner " + id,
                Set.of("JAVA", "SQL"));
    }

    private EnrollmentRequest ineligibleLearner(Long id) {

        return new EnrollmentRequest(
                id,
                "Learner " + id,
                Set.of("JAVA"));
    }

    private void fillCourse() {

        service.enrolUser(eligibleLearner(1L));
        service.enrolUser(eligibleLearner(2L));
        service.enrolUser(eligibleLearner(3L));
    }

    @Test
    void shouldEnrollLearnerWhenSeatAvailable() {

        EnrollemntResponse response =
                service.enrolUser(eligibleLearner(1L));

        assertEquals("ENROLLED", response.getStatus());
        assertEquals(1, enrollmentRepository.count());
        assertTrue(service.getWaitlistedEnrollments()
                .isEmpty());
    }

    @Test
    void shouldWaitlistLearnerWhenCourseIsFull() {

        fillCourse();

        EnrollemntResponse response =
                service.enrolUser(eligibleLearner(4L));

        assertEquals("WAITLISTED", response.getStatus());
        assertEquals(3, enrollmentRepository.count());
        assertEquals(1,
                service.getWaitlistedEnrollments().size());
    }

    @Test
    void shouldRejectDuplicateEnrollment() {

        service.enrolUser(eligibleLearner(1L));

        assertThrows(
                EnrollmentNotFoundException.class,
                () -> service.enrolUser(
                        eligibleLearner(1L)));

        assertEquals(1, enrollmentRepository.count());
    }

    @Test
    void shouldRejectDuplicateWaitlistEntry() {

        fillCourse();

        service.enrolUser(eligibleLearner(4L));

        assertThrows(
                EnrollmentNotFoundException.class,
                () -> service.enrolUser(
                        eligibleLearner(4L)));

        assertEquals(1,
                service.getWaitlistedEnrollments().size());
    }

    @Test
    void shouldRejectIneligibleLearnerWhenSeatAvailable() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.enrolUser(
                        ineligibleLearner(1L)));

        assertEquals(0, enrollmentRepository.count());
    }

    @Test
    void shouldDropEnrollmentWhenWaitlistIsEmpty() {

        service.enrolUser(eligibleLearner(1L));

        DropEnrollmentResponse response =
                service.dropEnrollment(1L);

        assertEquals(1L, response.getLearnerId());
        assertNull(response.getPromotedLearnerId());
        assertEquals(0, enrollmentRepository.count());
    }

    @Test
    void shouldPromoteFirstWaitingLearner() {

        fillCourse();

        service.enrolUser(eligibleLearner(4L));
        service.enrolUser(eligibleLearner(5L));

        DropEnrollmentResponse response =
                service.dropEnrollment(2L);

        assertEquals(4L, response.getPromotedLearnerId());

        assertEquals(3, enrollmentRepository.count());

        assertTrue(enrollmentRepository
                .findByLearnerId(4L).isPresent());

        assertEquals(5L,
                service.getWaitlistedEnrollments()
                        .getFirst()
                        .getLearner()
                        .getLearnerId());

        assertEquals(WaitListStatus.PROMOTED,
                waitListRepository.findAll()
                        .getFirst().getStatus());
    }

    @Test
    void shouldSkipIneligibleLearnerAndPromoteNext() {

        fillCourse();

        service.enrolUser(ineligibleLearner(4L));
        service.enrolUser(eligibleLearner(5L));

        DropEnrollmentResponse response =
                service.dropEnrollment(2L);

        assertEquals(5L, response.getPromotedLearnerId());
        assertEquals(3, enrollmentRepository.count());

        assertTrue(enrollmentRepository
                .findByLearnerId(4L).isEmpty());

        assertTrue(enrollmentRepository
                .findByLearnerId(5L).isPresent());

        assertEquals(WaitListStatus.SKIPPED,
                waitListRepository.findAll()
                        .getFirst().getStatus());

        assertEquals(WaitListStatus.PROMOTED,
                waitListRepository.findAll()
                        .get(1).getStatus());
    }

    @Test
    void shouldKeepSeatVacantWhenAllWaitingAreIneligible() {

        fillCourse();

        service.enrolUser(ineligibleLearner(4L));
        service.enrolUser(ineligibleLearner(5L));

        DropEnrollmentResponse response =
                service.dropEnrollment(2L);

        assertNull(response.getPromotedLearnerId());
        assertEquals(2, enrollmentRepository.count());

        assertTrue(service.getWaitlistedEnrollments()
                .isEmpty());

        assertTrue(waitListRepository.findAll().stream()
                .allMatch(entry -> entry.getStatus()
                        == WaitListStatus.SKIPPED));
    }

    @Test
    void shouldThrowExceptionWhenEnrollmentNotFound() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.dropEnrollment(999L));
    }

    @Test
    void shouldRejectInvalidRequest() {

        EnrollmentRequest request =
                new EnrollmentRequest(
                        null, "Learner", Set.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.enrolUser(request));
    }

    @Test
    void shouldReturnEmptyListsInitially() {

        assertTrue(service.getEnrollments().isEmpty());

        assertTrue(service.getWaitlistedEnrollments()
                .isEmpty());
    }

    @Test
    void shouldNotExceedCapacityDuringConcurrentEnrollments()
            throws Exception {

        int totalLearners = 20;

        ExecutorService executor =
                Executors.newFixedThreadPool(10);

        CountDownLatch startLatch = new CountDownLatch(1);

        List<Future<EnrollemntResponse>> futures =
                new ArrayList<>();

        try {

            for (long i = 1; i <= totalLearners; i++) {

                final long learnerId = i;

                futures.add(executor.submit(() -> {

                    startLatch.await();

                    return service.enrolUser(
                            eligibleLearner(learnerId));
                }));
            }

            startLatch.countDown();

            for (Future<EnrollemntResponse> future : futures) {
                future.get(5, TimeUnit.SECONDS);
            }

            assertEquals(3, enrollmentRepository.count());

            assertEquals(17,
                    service.getWaitlistedEnrollments().size());

        } finally {
            executor.shutdownNow();
        }
    }
}
