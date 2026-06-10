package com.nexustp.teleport;

import com.nexustp.access.AccessResult;
import com.nexustp.access.ServerAccessService;
import com.nexustp.config.ConfigManager;
import com.nexustp.config.NexusConfig;
import com.nexustp.visibility.VisibilityService;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public final class TeleportService {
    private final ConfigManager configManager;
    private final ServerAccessService serverAccessService;
    private final VisibilityService visibilityService;

    public TeleportService(
            ConfigManager configManager,
            ServerAccessService serverAccessService,
            VisibilityService visibilityService) {
        this.configManager = Objects.requireNonNull(configManager, "configManager");
        this.serverAccessService = Objects.requireNonNull(serverAccessService, "serverAccessService");
        this.visibilityService = Objects.requireNonNull(visibilityService, "visibilityService");
    }

    public CompletableFuture<TeleportResult> teleport(CommandSource actor, Player subject, Player target) {
        NexusConfig config = configManager.current();
        if (!visibilityService.canSee(actor, target)) {
            return CompletableFuture.completedFuture(TeleportResult.failure(
                    TeleportResultType.TARGET_HIDDEN,
                    target.getUsername(),
                    subject.getUsername()));
        }

        Optional<ServerConnection> targetConnection = target.getCurrentServer();
        if (targetConnection.isEmpty()) {
            return CompletableFuture.completedFuture(TeleportResult.failure(
                    TeleportResultType.TARGET_NOT_FOUND,
                    target.getUsername(),
                    subject.getUsername()));
        }

        RegisteredServer destination = targetConnection.get().getServer();
        AccessResult accessResult = serverAccessService.canAccess(subject, destination);
        if (!accessResult.allowed()) {
            return CompletableFuture.completedFuture(TeleportResult.failure(
                    accessResult.teleportResultType(),
                    target.getUsername(),
                    subject.getUsername()));
        }

        String destinationName = destination.getServerInfo().getName();
        boolean sameServer = subject.getCurrentServer()
                .map(ServerConnection::getServer)
                .map(destination::equals)
                .orElse(false);

        if (sameServer) {
            if (!config.settings().allowSameServerTeleport()) {
                return CompletableFuture.completedFuture(TeleportResult.failure(
                        TeleportResultType.SERVER_DISABLED,
                        target.getUsername(),
                        subject.getUsername()));
            }
            return CompletableFuture.completedFuture(TeleportResult.success(
                    target.getUsername(),
                    subject.getUsername(),
                    destinationName,
                    true,
                    config.settings().exactLocationTeleport()));
        }

        if (!config.settings().allowCrossServerTeleport()) {
            return CompletableFuture.completedFuture(TeleportResult.failure(
                    TeleportResultType.SERVER_DISABLED,
                    target.getUsername(),
                    subject.getUsername()));
        }

        return subject.createConnectionRequest(destination)
                .connect()
                .orTimeout(config.settings().teleportTimeoutSeconds(), TimeUnit.SECONDS)
                .handle((result, throwable) -> {
                    if (throwable != null || result == null || !result.isSuccessful()) {
                        return TeleportResult.failure(
                                TeleportResultType.CONNECTION_FAILED,
                                target.getUsername(),
                                subject.getUsername());
                    }
                    return TeleportResult.success(
                            target.getUsername(),
                            subject.getUsername(),
                            destinationName,
                            false,
                            config.settings().exactLocationTeleport());
                });
    }
}
