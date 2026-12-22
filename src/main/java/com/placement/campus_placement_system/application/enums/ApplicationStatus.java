package com.placement.campus_placement_system.application.enums;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Lifecycle states of a student's job application with enforced forward transitions.
 */
public enum ApplicationStatus {
    APPLIED,
    UNDER_REVIEW,
    SHORTLISTED,
    REJECTED,
    ASSESSMENT,
    INTERVIEW,
    SELECTED,
    OFFERED,
    ACCEPTED,
    DECLINED;

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED_TRANSITIONS =
            new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(APPLIED, EnumSet.of(UNDER_REVIEW, SHORTLISTED, ASSESSMENT, INTERVIEW, REJECTED));
        ALLOWED_TRANSITIONS.put(UNDER_REVIEW, EnumSet.of(SHORTLISTED, ASSESSMENT, INTERVIEW, REJECTED));
        ALLOWED_TRANSITIONS.put(SHORTLISTED, EnumSet.of(ASSESSMENT, INTERVIEW, SELECTED, OFFERED, REJECTED));
        ALLOWED_TRANSITIONS.put(ASSESSMENT, EnumSet.of(SHORTLISTED, INTERVIEW, SELECTED, OFFERED, REJECTED));
        ALLOWED_TRANSITIONS.put(INTERVIEW, EnumSet.of(SELECTED, OFFERED, REJECTED));
        ALLOWED_TRANSITIONS.put(SELECTED, EnumSet.of(OFFERED, ACCEPTED, DECLINED, REJECTED));
        ALLOWED_TRANSITIONS.put(OFFERED, EnumSet.of(ACCEPTED, DECLINED));
        ALLOWED_TRANSITIONS.put(ACCEPTED, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED_TRANSITIONS.put(DECLINED, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED_TRANSITIONS.put(REJECTED, EnumSet.noneOf(ApplicationStatus.class));
    }

    public boolean canTransitionTo(ApplicationStatus target) {
        if (target == this) {
            return true;
        }
        return ALLOWED_TRANSITIONS.getOrDefault(this, EnumSet.noneOf(ApplicationStatus.class)).contains(target);
    }
}
