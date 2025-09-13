package com.denmit.tasktracker.model.enums;

import java.util.Set;

public enum Status {
    NEW,
    IN_PROGRESS,
    PAUSED,
    DONE;

    private Set<Status> allowedNextStatuses;

    static {
        NEW.allowedNextStatuses = Set.of(IN_PROGRESS, DONE);
        IN_PROGRESS.allowedNextStatuses = Set.of(PAUSED, DONE);
        PAUSED.allowedNextStatuses = Set.of(IN_PROGRESS, DONE);
        DONE.allowedNextStatuses = Set.of();
    }

    public boolean canTransitionTo(Status newStatus) {
        return allowedNextStatuses.contains(newStatus);
    }
}

