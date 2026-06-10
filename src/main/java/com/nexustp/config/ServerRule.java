package com.nexustp.config;

import java.util.Set;
import java.util.UUID;

public record ServerRule(boolean whitelistEnabled, Set<UUID> whitelist, Set<UUID> blacklist) {
}
