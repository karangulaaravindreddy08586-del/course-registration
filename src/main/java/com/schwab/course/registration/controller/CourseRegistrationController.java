package com.schwab.course.registration.controller;

import com.schwab.course.registration.dto.EnrollemntResponse;
import com.schwab.course.registration.dto.EnrollmentRequest;
import com.schwab.course.registration.service.CourseRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CourseRegistrationController {

    @Autowired
    CourseRegistrationService courseRegistrationService;

    @PostMapping("/enrollments")
    public ResponseEntity<EnrollemntResponse> enrolUser(
            @RequestBody EnrollmentRequest request) {

        return ResponseEntity.ok(
                courseRegistrationService.enrolUser(request));
    }

    @DeleteMapping("/enrollments/{learnerId}")
    public ResponseEntity<?> dropEnrollment(
            @PathVariable Long learnerId) {

        return ResponseEntity.status(501).build();
    }

    @GetMapping("/enrollments")
    public ResponseEntity<?> getEnrollments() {

        return ResponseEntity.status(501).build();
    }

    @GetMapping("/waitlist")
    public ResponseEntity<?> getWaitlistedEnrollments() {

        return ResponseEntity.status(501).build();
    }
}
