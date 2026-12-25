package com.schwab.course.registration.repository.impl;

import com.schwab.course.registration.entity.WaitListEntry;
import com.schwab.course.registration.enums.WaitListStatus;
import com.schwab.course.registration.repository.WaitListRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class WaitListRepositoryImpl implements WaitListRepository {
    private final Map<UUID, WaitListEntry> waitListEntryMap =
            new LinkedHashMap<>();

    @Override
    public WaitListEntry save(WaitListEntry waitListEntry) {

        waitListEntryMap.put(
                waitListEntry.getWaitListEntryId(),
                waitListEntry);

        return waitListEntry;
    }

    @Override
    public Optional<WaitListEntry> findWaitingByLearnerId(
            Long learnerId) {

        return waitListEntryMap.values().stream()
                .filter(entry -> Objects.equals(
                        entry.getLearner().getLearnerId(),
                        learnerId))
                .filter(entry -> entry.getStatus()
                        == WaitListStatus.WAITING)
                .findFirst();
    }

    @Override
    public Optional<WaitListEntry> findNextWaiting() {

        return waitListEntryMap.values().stream()
                .filter(entry -> entry.getStatus()
                        == WaitListStatus.WAITING)
                .findFirst();
    }

    @Override
    public List<WaitListEntry> findAllWaiting() {

        return waitListEntryMap.values().stream()
                .filter(entry -> entry.getStatus()
                        == WaitListStatus.WAITING)
                .toList();
    }

    @Override
    public List<WaitListEntry> findAll() {

        return List.copyOf(waitListEntryMap.values());
    }

    @Override
    public void updateStatus(
            UUID entryId, WaitListStatus status) {

        WaitListEntry entry =
                waitListEntryMap.get(entryId);

        if (entry == null) {
            throw new IllegalArgumentException(
                    "Waitlist entry not found: " + entryId);
        }

        entry.setStatus(status);
    }
}
