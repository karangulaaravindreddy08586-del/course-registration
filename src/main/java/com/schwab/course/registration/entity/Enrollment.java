package com.schwab.course.registration.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class Enrollment {
    private UUID enrollmentId;
    private Learner learner;
    private LocalDateTime enrolledAt;
}
