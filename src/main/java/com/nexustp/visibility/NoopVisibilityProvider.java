package com.nexustp.visibility;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;

public final class NoopVisibilityProvider implements VisibilityProvider {
    @Override
    public VisibilityResult visibility(CommandSource viewer, Player target) {
        return VisibilityResult.VISIBLE;
    }
}
