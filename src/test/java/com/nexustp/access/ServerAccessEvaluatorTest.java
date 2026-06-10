package com.nexustp.access;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nexustp.config.MessageConfig;
import com.nexustp.config.NexusConfig;
import com.nexustp.config.PermissionConfig;
import com.nexustp.config.ServerAccessConfig;
import com.nexustp.config.ServerListConfig;
import com.nexustp.config.ServerRule;
import com.nexustp.config.SettingsConfig;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ServerAccessEvaluatorTest {
    private final ServerAccessEvaluator evaluator = new ServerAccessEvaluator();

    @Test
    void deniesDisabledServerWithoutBypass() {
        UUID playerId = UUID.randomUUID();
        NexusConfig config = config(
                new ServerListConfig(Set.of(), Set.of("staff")),
                new ServerAccessConfig(Map.of()));

        AccessResult result = evaluator.evaluate(playerId, permission -> false, "staff", config);

        assertEquals(AccessResult.SERVER_DISABLED, result);
    }

    @Test
    void allowsDisabledServerWithBypass() {
        UUID playerId = UUID.randomUUID();
        NexusConfig config = config(
                new ServerListConfig(Set.of(), Set.of("staff")),
                new ServerAccessConfig(Map.of()));

        AccessResult result = evaluator.evaluate(
                playerId,
                permission -> permission.equals(config.permissions().bypassDisabledServer()),
                "staff",
                config);

        assertEquals(AccessResult.ALLOWED, result);
    }

    @Test
    void deniesPlayerMissingWhitelistEntry() {
        UUID playerId = UUID.randomUUID();
        NexusConfig config = config(
                new ServerListConfig(Set.of(), Set.of()),
                new ServerAccessConfig(Map.of("survival", new ServerRule(true, Set.of(UUID.randomUUID()), Set.of()))));

        AccessResult result = evaluator.evaluate(playerId, permission -> false, "Survival", config);

        assertEquals(AccessResult.NOT_WHITELISTED, result);
    }

    @Test
    void deniesBlacklistedPlayer() {
        UUID playerId = UUID.randomUUID();
        NexusConfig config = config(
                new ServerListConfig(Set.of(), Set.of()),
                new ServerAccessConfig(Map.of("survival", new ServerRule(false, Set.of(), Set.of(playerId)))));

        AccessResult result = evaluator.evaluate(playerId, permission -> false, "survival", config);

        assertEquals(AccessResult.BLACKLISTED, result);
    }

    private static NexusConfig config(ServerListConfig serverList, ServerAccessConfig accessConfig) {
        NexusConfig defaults = NexusConfig.defaults();
        SettingsConfig settings = defaults.settings();
        MessageConfig messages = defaults.messages();
        PermissionConfig permissions = defaults.permissions();
        return new NexusConfig(settings, messages, serverList, permissions, accessConfig);
    }
}
