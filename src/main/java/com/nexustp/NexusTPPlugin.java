package com.nexustp;

import com.google.inject.Inject;
import com.nexustp.access.ServerAccessEvaluator;
import com.nexustp.access.ServerAccessService;
import com.nexustp.command.NexusTPCommand;
import com.nexustp.command.TeleportCommand;
import com.nexustp.config.ConfigManager;
import com.nexustp.message.MessageService;
import com.nexustp.teleport.TeleportService;
import com.nexustp.visibility.NoopVisibilityProvider;
import com.nexustp.visibility.VisibilityService;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;

@Plugin(
        id = "nexustp",
        name = "NexusTP",
        version = "1.0.0",
        description = "Velocity-native cross-server teleportation.",
        authors = {"EnoughForYou"})
public final class NexusTPPlugin {
    public static final String VERSION = "1.0.0";

    private final ProxyServer proxyServer;
    private final Logger logger;
    private final Path dataDirectory;

    @Inject
    public NexusTPPlugin(ProxyServer proxyServer, Logger logger, @DataDirectory Path dataDirectory) {
        this.proxyServer = proxyServer;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        ConfigManager configManager = new ConfigManager(dataDirectory, logger);
        configManager.loadInitial();

        MessageService messageService = new MessageService(configManager);
        VisibilityService visibilityService = new VisibilityService(configManager, List.of(new NoopVisibilityProvider()));
        ServerAccessService serverAccessService = new ServerAccessService(configManager, new ServerAccessEvaluator());
        TeleportService teleportService = new TeleportService(configManager, serverAccessService, visibilityService);

        CommandManager commandManager = proxyServer.getCommandManager();
        CommandMeta teleportMeta = commandManager.metaBuilder("tp")
                .plugin(this)
                .build();
        commandManager.register(teleportMeta, new TeleportCommand(
                proxyServer,
                configManager,
                messageService,
                teleportService,
                visibilityService));

        CommandMeta nexusMeta = commandManager.metaBuilder("nexustp")
                .aliases("ntp")
                .plugin(this)
                .build();
        commandManager.register(nexusMeta, new NexusTPCommand(configManager, messageService, VERSION));

        logger.info("NexusTP {} enabled.", VERSION);
    }
}
