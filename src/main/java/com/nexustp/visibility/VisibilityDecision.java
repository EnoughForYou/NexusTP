package com.nexustp.visibility;

import java.util.Collection;

public final class VisibilityDecision {
    private VisibilityDecision() {
    }

    public static boolean canSee(boolean hasBypass, Collection<VisibilityResult> results) {
        if (hasBypass) {
            return true;
        }

        if (results.contains(VisibilityResult.HIDDEN)) {
            return false;
        }

        return !results.contains(VisibilityResult.UNKNOWN);
    }
}
