package com.nexustp.access;

import com.nexustp.config.NexusConfig;
import com.nexustp.config.ServerRule;
import java.util.Locale;
import java.util.UUID;

public final class ServerAccessEvaluator {
    public AccessResult evaluate(UUID playerId, PermissionResolver permissions, String serverName, NexusConfig config) {
        if (permissions.hasPermission(config.permissions().adminBypass())) {
            return AccessResult.ALLOWED;
        }

        String normalizedServer = serverName.toLowerCase(Locale.ROOT);
        if (!config.servers().enabled().isEmpty()
                && !config.servers().enabled().contains(normalizedServer)
                && !permissions.hasPermission(config.permissions().bypassDisabledServer())) {
            return AccessResult.SERVER_DISABLED;
        }

        if (config.servers().disabled().contains(normalizedServer)
                && !permissions.hasPermission(config.permissions().bypassDisabledServer())) {
            return AccessResult.SERVER_DISABLED;
        }

        ServerRule rule = config.accessControl().ruleFor(normalizedServer);
        if (rule == null) {
            return AccessResult.ALLOWED;
        }

        if (config.settings().respectBlacklist()
                && rule.blacklist().contains(playerId)
                && !permissions.hasPermission(config.permissions().bypassBlacklist())) {
            return AccessResult.BLACKLISTED;
        }

        if (config.settings().respectWhitelist()
                && rule.whitelistEnabled()
                && !rule.whitelist().contains(playerId)
                && !permissions.hasPermission(config.permissions().bypassWhitelist())) {
            return AccessResult.NOT_WHITELISTED;
        }

        return AccessResult.ALLOWED;
    }
}
