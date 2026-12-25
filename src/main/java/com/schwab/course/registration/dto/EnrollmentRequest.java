package com.schwab.course.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data@AllArgsConstructor
public class EnrollmentRequest {
    Long learnerId;
    String learnerName;
    Set<String> completedPrerequisites;
}
