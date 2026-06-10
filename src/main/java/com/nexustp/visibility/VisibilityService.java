package com.nexustp.visibility;

import com.nexustp.config.ConfigManager;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class VisibilityService {
    private final ConfigManager configManager;
    private final List<VisibilityProvider> providers;

    public VisibilityService(ConfigManager configManager, List<VisibilityProvider> providers) {
        this.configManager = Objects.requireNonNull(configManager, "configManager");
        this.providers = List.copyOf(providers);
    }

    public boolean canSee(CommandSource viewer, Player target) {
        if (!configManager.current().settings().checkTargetVanish()) {
            return true;
        }

        if (viewer.hasPermission(configManager.current().permissions().adminBypass())
                || viewer.hasPermission(configManager.current().permissions().bypassVanish())) {
            return true;
        }

        if (providers.isEmpty()) {
            return true;
        }

        List<VisibilityResult> results = new ArrayList<>();
        for (VisibilityProvider provider : providers) {
            results.add(provider.visibility(viewer, target));
        }
        return VisibilityDecision.canSee(false, results);
    }
}
