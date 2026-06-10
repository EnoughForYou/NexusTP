package com.nexustp.visibility;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;

public interface VisibilityProvider {
    VisibilityResult visibility(CommandSource viewer, Player target);
}
