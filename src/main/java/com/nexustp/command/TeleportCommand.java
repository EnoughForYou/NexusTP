package com.nexustp.command;

import com.nexustp.config.ConfigManager;
import com.nexustp.config.NexusConfig;
import com.nexustp.message.MessageService;
import com.nexustp.teleport.TeleportResult;
import com.nexustp.teleport.TeleportResultType;
import com.nexustp.teleport.TeleportService;
import com.nexustp.util.Placeholders;
import com.nexustp.visibility.VisibilityService;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public final class TeleportCommand implements SimpleCommand {
    private final ProxyServer proxyServer;
    private final ConfigManager configManager;
    private final MessageService messageService;
    private final TeleportService teleportService;
    private final VisibilityService visibilityService;

    public TeleportCommand(
            ProxyServer proxyServer,
            ConfigManager configManager,
            MessageService messageService,
            TeleportService teleportService,
            VisibilityService visibilityService) {
        this.proxyServer = Objects.requireNonNull(proxyServer, "proxyServer");
        this.configManager = Objects.requireNonNull(configManager, "configManager");
        this.messageService = Objects.requireNonNull(messageService, "messageService");
        this.teleportService = Objects.requireNonNull(teleportService, "teleportService");
        this.visibilityService = Objects.requireNonNull(visibilityService, "visibilityService");
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] arguments = invocation.arguments();
        NexusConfig config = configManager.current();

        if (arguments.length == 1) {
            executeSelfTeleport(source, arguments[0], config);
            return;
        }

        if (arguments.length == 2) {
            executeOtherTeleport(source, arguments[0], arguments[1], config);
            return;
        }

        messageService.send(source, "invalid-usage");
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] arguments = invocation.arguments();
        String prefix = arguments.length == 0 ? "" : arguments[arguments.length - 1].toLowerCase(Locale.ROOT);

        if (arguments.length <= 1 || (arguments.length == 2 && canUseOthers(source))) {
            return proxyServer.getAllPlayers().stream()
                    .filter(player -> visibilityService.canSee(source, player))
                    .map(Player::getUsername)
                    .filter(username -> username.toLowerCase(Locale.ROOT).startsWith(prefix))
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        }

        return List.of();
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        return true;
    }

    private void executeSelfTeleport(CommandSource source, String targetName, NexusConfig config) {
        if (!(source instanceof Player subject)) {
            messageService.send(source, "console-unsupported");
            return;
        }

        if (!canUseSelf(source)) {
            messageService.send(source, "no-permission");
            return;
        }

        Optional<Player> target = proxyServer.getPlayer(targetName);
        if (target.isEmpty() || !visibilityService.canSee(source, target.get())) {
            messageService.send(source, "player-not-found");
            return;
        }

        messageService.send(source, "teleport-started", Placeholders.of("target", target.get().getUsername()));
        teleportService.teleport(source, subject, target.get())
                .thenAccept(result -> sendResult(source, subject, result, false));
    }

    private void executeOtherTeleport(CommandSource source, String subjectName, String targetName, NexusConfig config) {
        if (!config.settings().allowConsoleTeleport() && !(source instanceof Player)) {
            messageService.send(source, "console-unsupported");
            return;
        }

        if (!canUseOthers(source)) {
            messageService.send(source, "no-permission");
            return;
        }

        Optional<Player> subject = proxyServer.getPlayer(subjectName);
        Optional<Player> target = proxyServer.getPlayer(targetName);
        if (subject.isEmpty() || target.isEmpty() || !visibilityService.canSee(source, target.get())) {
            messageService.send(source, "player-not-found");
            return;
        }

        messageService.send(source, "teleport-started", Placeholders.of("target", target.get().getUsername()));
        teleportService.teleport(source, subject.get(), target.get())
                .thenAccept(result -> sendResult(source, subject.get(), result, true));
    }

    private void sendResult(CommandSource actor, Player subject, TeleportResult result, boolean teleportedOther) {
        if (result.successful()) {
            if (teleportedOther) {
                messageService.send(actor, "teleport-success-other", Placeholders.of(
                        "player", result.subjectName(),
                        "target", result.targetName()));
            } else {
                messageService.send(actor, "teleport-success", Placeholders.of("target", result.targetName()));
            }

            if (!result.exactLocationTeleport()) {
                messageService.send(subject, "exact-location-unavailable", Placeholders.of("server", result.serverName()));
            }
            return;
        }

        String messageKey = switch (result.type()) {
            case TARGET_NOT_FOUND, TARGET_HIDDEN -> "player-not-found";
            case SERVER_DISABLED -> "server-blocked";
            case NOT_WHITELISTED -> "whitelist-denied";
            case BLACKLISTED -> "blacklist-denied";
            case CONNECTION_FAILED -> "connection-failed";
            case NO_PERMISSION -> "no-permission";
            case INVALID_USAGE -> "invalid-usage";
            case SUCCESS -> "teleport-success";
        };
        messageService.send(actor, messageKey);
    }

    private boolean canUseSelf(CommandSource source) {
        NexusConfig config = configManager.current();
        return !config.settings().requirePermission()
                || source.hasPermission(config.permissions().adminBypass())
                || source.hasPermission(config.permissions().teleportSelf());
    }

    private boolean canUseOthers(CommandSource source) {
        NexusConfig config = configManager.current();
        return !config.settings().requirePermission()
                || source.hasPermission(config.permissions().adminBypass())
                || source.hasPermission(config.permissions().teleportOthers());
    }
}
