package com.college.complaintmanagement;

import com.college.complaintmanagement.enums.ComplaintStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintStatusTransitionTest {

    @Test
    void validNormalWorkflowTransitionsSucceed() {
        assertTrue(ComplaintStatus.SUBMITTED.canTransitionTo(ComplaintStatus.UNDER_REVIEW));
        assertTrue(ComplaintStatus.UNDER_REVIEW.canTransitionTo(ComplaintStatus.ASSIGNED));
        assertTrue(ComplaintStatus.ASSIGNED.canTransitionTo(ComplaintStatus.IN_PROGRESS));
        assertTrue(ComplaintStatus.IN_PROGRESS.canTransitionTo(ComplaintStatus.RESOLVED));
        assertTrue(ComplaintStatus.RESOLVED.canTransitionTo(ComplaintStatus.CLOSED));
    }

    @Test
    void validAlternativeAndReopenTransitionsSucceed() {
        assertTrue(ComplaintStatus.UNDER_REVIEW.canTransitionTo(ComplaintStatus.REJECTED));
        assertTrue(ComplaintStatus.RESOLVED.canTransitionTo(ComplaintStatus.REOPENED));
        assertTrue(ComplaintStatus.REOPENED.canTransitionTo(ComplaintStatus.ASSIGNED));
    }

    @Test
    void invalidTransitionsAreRejected() {
        assertFalse(ComplaintStatus.SUBMITTED.canTransitionTo(ComplaintStatus.RESOLVED));
        assertFalse(ComplaintStatus.CLOSED.canTransitionTo(ComplaintStatus.REOPENED));
        assertFalse(ComplaintStatus.REJECTED.canTransitionTo(ComplaintStatus.IN_PROGRESS));
        assertFalse(ComplaintStatus.IN_PROGRESS.canTransitionTo(ComplaintStatus.SUBMITTED));
    }
}
