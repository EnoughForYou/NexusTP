package com.nexustp.visibility;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class VisibilityDecisionTest {
    @Test
    void allowsVisibleTarget() {
        assertTrue(VisibilityDecision.canSee(false, List.of(VisibilityResult.VISIBLE)));
    }

    @Test
    void deniesHiddenTargetWithoutBypass() {
        assertFalse(VisibilityDecision.canSee(false, List.of(VisibilityResult.HIDDEN)));
    }

    @Test
    void deniesUnknownVisibilityWithoutBypass() {
        assertFalse(VisibilityDecision.canSee(false, List.of(VisibilityResult.UNKNOWN)));
    }

    @Test
    void allowsHiddenTargetWithBypass() {
        assertTrue(VisibilityDecision.canSee(true, List.of(VisibilityResult.HIDDEN)));
    }
}
