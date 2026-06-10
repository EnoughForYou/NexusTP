package com.nexustp.config;

import java.util.Map;

public record MessageConfig(String prefix, Map<String, String> messages) {
    public String get(String key) {
        return messages.getOrDefault(key, "&cMissing message: " + key);
    }
}
