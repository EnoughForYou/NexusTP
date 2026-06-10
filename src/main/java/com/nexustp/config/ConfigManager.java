package com.nexustp.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.LoaderOptions;

public final class ConfigManager {
    private static final String CONFIG_FILE = "config.yml";

    private final Path dataDirectory;
    private final Logger logger;
    private volatile NexusConfig currentConfig = NexusConfig.defaults();

    public ConfigManager(Path dataDirectory, Logger logger) {
        this.dataDirectory = Objects.requireNonNull(dataDirectory, "dataDirectory");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public NexusConfig current() {
        return currentConfig;
    }

    public void loadInitial() {
        try {
            ensureConfigExists();
            currentConfig = loadFromDisk();
        } catch (IOException | YAMLException | IllegalArgumentException exception) {
            logger.error("Failed to load NexusTP config. Using built-in defaults.", exception);
            currentConfig = NexusConfig.defaults();
        }
    }

    public ReloadResult reload() {
        try {
            ensureConfigExists();
            NexusConfig loaded = loadFromDisk();
            currentConfig = loaded;
            return ReloadResult.success();
        } catch (IOException | YAMLException | IllegalArgumentException exception) {
            logger.error("Failed to reload NexusTP config. Keeping previous config.", exception);
            return ReloadResult.failure(exception.getMessage());
        }
    }

    private void ensureConfigExists() throws IOException {
        Files.createDirectories(dataDirectory);
        Path configPath = dataDirectory.resolve(CONFIG_FILE);
        if (Files.exists(configPath)) {
            return;
        }

        try (InputStream inputStream = ConfigManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (inputStream == null) {
                throw new IOException("Default config.yml resource is missing.");
            }
            Files.copy(inputStream, configPath, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private NexusConfig loadFromDisk() throws IOException {
        Path configPath = dataDirectory.resolve(CONFIG_FILE);
        Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()));

        try (Reader reader = Files.newBufferedReader(configPath)) {
            Object loaded = yaml.load(reader);
            Map<String, Object> root = asMap(loaded);
            NexusConfig defaults = NexusConfig.defaults();
            SettingsConfig settings = parseSettings(section(root, "settings"), defaults.settings());
            MessageConfig messages = parseMessages(section(root, "messages"), defaults.messages());
            ServerListConfig serverList = parseServerList(section(root, "servers"));
            PermissionConfig permissions = parsePermissions(section(root, "permissions"), defaults.permissions());
            ServerAccessConfig accessControl = parseAccessControl(section(root, "access-control"));
            validate(settings);
            return new NexusConfig(settings, messages, serverList, permissions, accessControl);
        }
    }

    private static SettingsConfig parseSettings(Map<String, Object> values, SettingsConfig defaults) {
        return new SettingsConfig(
                string(values, "language", defaults.language()),
                bool(values, "require-permission", defaults.requirePermission()),
                bool(values, "allow-cross-server-teleport", defaults.allowCrossServerTeleport()),
                bool(values, "allow-same-server-teleport", defaults.allowSameServerTeleport()),
                bool(values, "allow-console-teleport", defaults.allowConsoleTeleport()),
                integer(values, "teleport-timeout-seconds", defaults.teleportTimeoutSeconds()),
                bool(values, "check-target-vanish", defaults.checkTargetVanish()),
                bool(values, "respect-whitelist", defaults.respectWhitelist()),
                bool(values, "respect-blacklist", defaults.respectBlacklist()),
                bool(values, "exact-location-teleport", defaults.exactLocationTeleport()));
    }

    private static MessageConfig parseMessages(Map<String, Object> values, MessageConfig defaults) {
        Map<String, String> messages = new LinkedHashMap<>(defaults.messages());
        String prefix = string(values, "prefix", defaults.prefix());
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            if (!"prefix".equals(entry.getKey())) {
                messages.put(entry.getKey(), String.valueOf(entry.getValue()));
            }
        }
        return new MessageConfig(prefix, Map.copyOf(messages));
    }

    private static ServerListConfig parseServerList(Map<String, Object> values) {
        return new ServerListConfig(
                lowercaseSet(stringSet(values.get("enabled"))),
                lowercaseSet(stringSet(values.get("disabled"))));
    }

    private static PermissionConfig parsePermissions(Map<String, Object> values, PermissionConfig defaults) {
        return new PermissionConfig(
                string(values, "admin-bypass", defaults.adminBypass()),
                string(values, "teleport-self", defaults.teleportSelf()),
                string(values, "teleport-others", defaults.teleportOthers()),
                string(values, "reload", defaults.reload()),
                string(values, "bypass-vanish", defaults.bypassVanish()),
                string(values, "bypass-whitelist", defaults.bypassWhitelist()),
                string(values, "bypass-blacklist", defaults.bypassBlacklist()),
                string(values, "bypass-disabled-server", defaults.bypassDisabledServer()));
    }

    private ServerAccessConfig parseAccessControl(Map<String, Object> values) {
        Map<String, Object> servers = section(values, "servers");
        Map<String, ServerRule> rules = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : servers.entrySet()) {
            Map<String, Object> rawRule = asMap(entry.getValue());
            Set<UUID> whitelist = uuidSet(rawRule.get("whitelist"), entry.getKey(), "whitelist");
            Set<UUID> blacklist = uuidSet(rawRule.get("blacklist"), entry.getKey(), "blacklist");
            boolean whitelistEnabled = bool(rawRule, "whitelist-enabled", false);
            rules.put(normalize(entry.getKey()), new ServerRule(whitelistEnabled, whitelist, blacklist));
        }
        return new ServerAccessConfig(Map.copyOf(rules));
    }

    private void validate(SettingsConfig settings) {
        if (settings.teleportTimeoutSeconds() < 1 || settings.teleportTimeoutSeconds() > 120) {
            throw new IllegalArgumentException("settings.teleport-timeout-seconds must be between 1 and 120.");
        }
    }

    private Set<UUID> uuidSet(Object value, String server, String listName) {
        Set<UUID> uuids = new LinkedHashSet<>();
        for (String uuidText : stringSet(value)) {
            try {
                uuids.add(UUID.fromString(uuidText));
            } catch (IllegalArgumentException exception) {
                logger.warn("Ignoring invalid UUID '{}' in access-control.servers.{}.{}", uuidText, server, listName);
            }
        }
        return Set.copyOf(uuids);
    }

    private static Map<String, Object> section(Map<String, Object> root, String key) {
        return asMap(root.get(key));
    }

    private static Map<String, Object> asMap(Object value) {
        if (!(value instanceof Map<?, ?> rawMap)) {
            return Map.of();
        }

        Map<String, Object> converted = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
            converted.put(String.valueOf(entry.getKey()), entry.getValue());
        }
        return converted;
    }

    private static Set<String> stringSet(Object value) {
        Set<String> values = new LinkedHashSet<>();
        if (value instanceof Iterable<?> iterable) {
            for (Object entry : iterable) {
                values.add(String.valueOf(entry));
            }
        }
        return Set.copyOf(values);
    }

    private static Set<String> lowercaseSet(Set<String> values) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String value : values) {
            normalized.add(normalize(value));
        }
        return Set.copyOf(normalized);
    }

    private static String string(Map<String, Object> values, String key, String fallback) {
        Object value = values.get(key);
        return value == null ? fallback : String.valueOf(value);
    }

    private static boolean bool(Map<String, Object> values, String key, boolean fallback) {
        Object value = values.get(key);
        if (value instanceof Boolean booleanValue) {
            return booleanValue;
        }
        if (value instanceof String stringValue) {
            return Boolean.parseBoolean(stringValue);
        }
        return fallback;
    }

    private static int integer(Map<String, Object> values, String key, int fallback) {
        Object value = values.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String stringValue) {
            try {
                return Integer.parseInt(stringValue);
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    private static String normalize(String value) {
        return value.toLowerCase(Locale.ROOT);
    }
}
