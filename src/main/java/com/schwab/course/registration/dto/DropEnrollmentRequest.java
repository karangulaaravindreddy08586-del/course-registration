package com.schwab.course.registration.dto;

import lombok.Data;

@Data
public class DropEnrollmentRequest {
    Long learnerId;
    Long promotedLearnerId;
    String message;
}
