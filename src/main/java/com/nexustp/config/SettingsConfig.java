package com.nexustp.config;

public record SettingsConfig(
        String language,
        boolean requirePermission,
        boolean allowCrossServerTeleport,
        boolean allowSameServerTeleport,
        boolean allowConsoleTeleport,
        int teleportTimeoutSeconds,
        boolean checkTargetVanish,
        boolean respectWhitelist,
        boolean respectBlacklist,
        boolean exactLocationTeleport) {
}
