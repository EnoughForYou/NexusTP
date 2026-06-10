package com.nexustp.access;

import com.nexustp.config.ConfigManager;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.util.Objects;

public final class ServerAccessService {
    private final ConfigManager configManager;
    private final ServerAccessEvaluator evaluator;

    public ServerAccessService(ConfigManager configManager, ServerAccessEvaluator evaluator) {
        this.configManager = Objects.requireNonNull(configManager, "configManager");
        this.evaluator = Objects.requireNonNull(evaluator, "evaluator");
    }

    public AccessResult canAccess(Player player, RegisteredServer destination) {
        return evaluator.evaluate(
                player.getUniqueId(),
                player::hasPermission,
                destination.getServerInfo().getName(),
                configManager.current());
    }
}
