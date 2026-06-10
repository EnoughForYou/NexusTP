package com.nexustp.message;

import com.nexustp.config.ConfigManager;
import com.velocitypowered.api.command.CommandSource;
import java.util.Map;
import java.util.Objects;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class MessageService {
    private final ConfigManager configManager;
    private final LegacyComponentSerializer serializer = LegacyComponentSerializer.legacyAmpersand();

    public MessageService(ConfigManager configManager) {
        this.configManager = Objects.requireNonNull(configManager, "configManager");
    }

    public void send(CommandSource source, String key) {
        send(source, key, Map.of());
    }

    public void send(CommandSource source, String key, Map<String, String> placeholders) {
        source.sendMessage(component(key, placeholders));
    }

    public Component component(String key, Map<String, String> placeholders) {
        String raw = configManager.current().messages().prefix() + configManager.current().messages().get(key);
        for (Map.Entry<String, String> placeholder : placeholders.entrySet()) {
            raw = raw.replace("%" + placeholder.getKey() + "%", placeholder.getValue());
        }
        return serializer.deserialize(raw);
    }
}
