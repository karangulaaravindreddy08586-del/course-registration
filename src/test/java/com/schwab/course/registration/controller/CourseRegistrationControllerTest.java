package com.schwab.course.registration.controller;

import com.schwab.course.registration.dto.*;
import com.schwab.course.registration.exception.*;
import com.schwab.course.registration.service
        .CourseRegistrationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup
        .MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.*;

public class CourseRegistrationControllerTest {
    private MockMvc mockMvc;

    private CourseRegistrationService service;

    @BeforeEach
    void setUp() {

        service = mock(CourseRegistrationService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new CourseRegistrationController(
                                service))
                .setControllerAdvice(
                        new GlobalExceptionhandler())
                .build();
    }

    @Test
    void shouldEnrollLearner() throws Exception {

        when(service.enrolUser(any(EnrollmentRequest.class)))
                .thenReturn(new EnrollemntResponse(
                        1L,
                        "Learner 1",
                        "ENROLLED",
                        "Learner enrolled successfully"));

        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "learnerId": 1,
                                  "learnerName": "Learner 1",
                                  "completedPrerequisites":
                                      ["JAVA", "SQL"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("ENROLLED"));
    }

    @Test
    void shouldReturnConflictForDuplicateEnrollment()
            throws Exception {

        when(service.enrolUser(any(EnrollmentRequest.class)))
                .thenThrow(new IllegalStateException(
                        "Learner is already enrolled"));

        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "learnerId": 1,
                                  "learnerName": "Learner 1",
                                  "completedPrerequisites":
                                      ["JAVA", "SQL"]
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturnNotFoundForUnknownEnrollment()
            throws Exception {

        when(service.dropEnrollment(999L))
                .thenThrow(new EnrollmentNotFoundException(
                        "Learner is not enrolled"));

        mockMvc.perform(delete("/api/enrollments/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDropEnrollment() throws Exception {

        when(service.dropEnrollment(1L))
                .thenReturn(new DropEnrollmentResponse(
                        1L, 4L,
                        "Enrollment dropped successfully"));

        mockMvc.perform(delete("/api/enrollments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promotedLearnerId")
                        .value(4));
    }

    @Test
    void shouldReturnEnrollments() throws Exception {

        when(service.getEnrollments())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/enrollments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldReturnWaitlist() throws Exception {

        when(service.getWaitlistedEnrollments())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/waitlist"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
