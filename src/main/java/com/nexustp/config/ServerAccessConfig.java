package com.nexustp.config;

import java.util.Map;

public record ServerAccessConfig(Map<String, ServerRule> servers) {
    public ServerRule ruleFor(String serverName) {
        return servers.get(serverName.toLowerCase());
    }
}
