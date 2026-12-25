package com.schwab.course.registration.entity;

import com.schwab.course.registration.enums.WaitListStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
public class WaitListEntry {

    private UUID waitListEntryId;
    private Learner learner;
    private LocalDateTime joinedAt;
    private WaitListStatus status;
    private Set<String> completedPrerequisites;
}
