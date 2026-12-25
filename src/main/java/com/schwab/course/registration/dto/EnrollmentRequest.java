package com.schwab.course.registration.dto;

import lombok.Data;

import java.util.Set;

@Data
public class EnrollmentRequest {
    Long learnerId;
    String learnerName;
    Set<String> completedPrerequisites;
}
