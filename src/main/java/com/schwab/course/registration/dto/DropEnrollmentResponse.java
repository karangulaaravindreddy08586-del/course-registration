package com.schwab.course.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DropEnrollmentResponse {
    private Long learnerId;
    private Long promotedLearnerId;
    private String message;
}
