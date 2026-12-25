package com.schwab.course.registration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EnrollemntResponse {
    Long learnerId;
    String learnerName;
    String status;
    String message;
}
