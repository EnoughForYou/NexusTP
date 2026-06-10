package com.nexustp.config;

import java.util.Set;

public record ServerListConfig(Set<String> enabled, Set<String> disabled) {
}
