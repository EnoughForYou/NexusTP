package com.nexustp.access;

import com.nexustp.teleport.TeleportResultType;

public enum AccessResult {
    ALLOWED(null, null),
    SERVER_DISABLED("server-blocked", TeleportResultType.SERVER_DISABLED),
    NOT_WHITELISTED("whitelist-denied", TeleportResultType.NOT_WHITELISTED),
    BLACKLISTED("blacklist-denied", TeleportResultType.BLACKLISTED);

    private final String messageKey;
    private final TeleportResultType teleportResultType;

    AccessResult(String messageKey, TeleportResultType teleportResultType) {
        this.messageKey = messageKey;
        this.teleportResultType = teleportResultType;
    }

    public boolean allowed() {
        return this == ALLOWED;
    }

    public String messageKey() {
        return messageKey;
    }

    public TeleportResultType teleportResultType() {
        return teleportResultType;
    }
}
