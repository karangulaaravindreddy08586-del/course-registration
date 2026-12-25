package com.schwab.course.registration.controller;

import com.schwab.course.registration.dto.DropEnrollmentResponse;
import com.schwab.course.registration.dto.EnrollemntResponse;
import com.schwab.course.registration.dto.EnrollmentRequest;
import com.schwab.course.registration.entity.Enrollment;
import com.schwab.course.registration.entity.WaitListEntry;
import com.schwab.course.registration.service.CourseRegistrationService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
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
    public ResponseEntity<DropEnrollmentResponse> dropEnrollment(
            @PathVariable Long learnerId) {

        return ResponseEntity.ok(
                courseRegistrationService.dropEnrollment(learnerId));
    }

    @GetMapping("/enrollments")
    public ResponseEntity<List<Enrollment>> getEnrollments() {

        return ResponseEntity.ok(
                courseRegistrationService.getEnrollments());
    }

    @GetMapping("/waitlist")
    public ResponseEntity<List<WaitListEntry>> getWaitlistedEnrollments() {

        return ResponseEntity.ok(
                courseRegistrationService.getWaitlistedEnrollments());
    }
}
