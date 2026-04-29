package com.eventmanager.enums;

public enum EventStatus {
    /** Submitted by organizer, awaiting admin review */
    PENDING,
    /** Approved by admin — visible in public listings */
    APPROVED,
    /** Rejected by admin */
    REJECTED,
    /** Cancelled by organizer or admin */
    CANCELLED
}
