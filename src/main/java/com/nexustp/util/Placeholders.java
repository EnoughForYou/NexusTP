package com.nexustp.util;

import java.util.Map;

public final class Placeholders {
    private Placeholders() {
    }

    public static Map<String, String> of(String key, String value) {
        return Map.of(key, value);
    }

    public static Map<String, String> of(String firstKey, String firstValue, String secondKey, String secondValue) {
        return Map.of(firstKey, firstValue, secondKey, secondValue);
    }
}
