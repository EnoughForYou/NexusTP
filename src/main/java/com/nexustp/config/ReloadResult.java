package com.nexustp.config;

public record ReloadResult(boolean successful, String errorMessage) {
    public static ReloadResult success() {
        return new ReloadResult(true, "");
    }

    public static ReloadResult failure(String errorMessage) {
        return new ReloadResult(false, errorMessage);
    }
}
