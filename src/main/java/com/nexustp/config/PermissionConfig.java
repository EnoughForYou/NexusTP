package com.nexustp.config;

public record PermissionConfig(
        String adminBypass,
        String teleportSelf,
        String teleportOthers,
        String reload,
        String bypassVanish,
        String bypassWhitelist,
        String bypassBlacklist,
        String bypassDisabledServer) {
}
