package com.nexustp.config;

import java.util.Map;
import java.util.Set;

public record NexusConfig(
        SettingsConfig settings,
        MessageConfig messages,
        ServerListConfig servers,
        PermissionConfig permissions,
        ServerAccessConfig accessControl) {

    public static NexusConfig defaults() {
        SettingsConfig settings = new SettingsConfig("en_us", true, true, true, true, 10, true, true, true, false);
        MessageConfig messages = new MessageConfig("&8[&bNexusTP&8]&r ", Map.ofEntries(
                Map.entry("no-permission", "&cYou do not have permission to use this command."),
                Map.entry("player-not-found", "&cPlayer not found."),
                Map.entry("target-vanished", "&cPlayer not found."),
                Map.entry("server-blocked", "&cYou cannot teleport to that server."),
                Map.entry("whitelist-denied", "&cYou are not whitelisted for that server."),
                Map.entry("blacklist-denied", "&cYou are blacklisted from that server."),
                Map.entry("teleport-started", "&aTeleporting to &f%target%&a..."),
                Map.entry("teleport-success", "&aTeleported to &f%target%&a."),
                Map.entry("teleport-success-other", "&aTeleported &f%player% &ato &f%target%&a."),
                Map.entry("exact-location-unavailable", "&eConnected to &f%server%&e. Exact location teleport requires a backend companion plugin."),
                Map.entry("connection-failed", "&cCould not connect to the destination server."),
                Map.entry("invalid-usage", "&cUsage: /tp <player> or /tp <player> <targetPlayer>"),
                Map.entry("console-unsupported", "&cConsole must use /tp <player> <targetPlayer>."),
                Map.entry("reload-success", "&aNexusTP configuration reloaded."),
                Map.entry("reload-failed", "&cNexusTP reload failed. Previous config is still active."),
                Map.entry("info", "&bNexusTP &f%version% &7- Velocity cross-server teleportation.")));
        PermissionConfig permissions = new PermissionConfig(
                "nexustp.admin.bypass",
                "nexustp.command.tp",
                "nexustp.command.tp.others",
                "nexustp.command.reload",
                "nexustp.bypass.vanish",
                "nexustp.bypass.whitelist",
                "nexustp.bypass.blacklist",
                "nexustp.bypass.disabled-server");
        return new NexusConfig(
                settings,
                messages,
                new ServerListConfig(Set.of(), Set.of()),
                permissions,
                new ServerAccessConfig(Map.of()));
    }
}
