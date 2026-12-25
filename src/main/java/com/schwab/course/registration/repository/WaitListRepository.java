package com.schwab.course.registration.repository;

import com.schwab.course.registration.entity.WaitListEntry;
import com.schwab.course.registration.enums.WaitListStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WaitListRepository {
    WaitListEntry save(WaitListEntry waitListEntry);
    Optional<WaitListEntry> findWaitingByLearnerId(Long learnerId);
    Optional<WaitListEntry> findNextWaiting();
    List<WaitListEntry> findAllWaiting();
    List<WaitListEntry> findAll();
    void updateStatus(UUID entryId, WaitListStatus waitListStatus);
}
