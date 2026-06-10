package com.nexustp.command;

import com.nexustp.config.ConfigManager;
import com.nexustp.config.NexusConfig;
import com.nexustp.config.ReloadResult;
import com.nexustp.message.MessageService;
import com.nexustp.util.Placeholders;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import java.util.List;
import java.util.Objects;

public final class NexusTPCommand implements SimpleCommand {
    private final ConfigManager configManager;
    private final MessageService messageService;
    private final String version;

    public NexusTPCommand(ConfigManager configManager, MessageService messageService, String version) {
        this.configManager = Objects.requireNonNull(configManager, "configManager");
        this.messageService = Objects.requireNonNull(messageService, "messageService");
        this.version = Objects.requireNonNull(version, "version");
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        String[] arguments = invocation.arguments();
        if (arguments.length == 1 && "reload".equalsIgnoreCase(arguments[0])) {
            executeReload(source);
            return;
        }

        if (arguments.length == 0 || (arguments.length == 1 && "info".equalsIgnoreCase(arguments[0]))) {
            messageService.send(source, "info", Placeholders.of("version", version));
            return;
        }

        messageService.send(source, "invalid-usage");
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        if (invocation.arguments().length <= 1) {
            return List.of("info", "reload");
        }
        return List.of();
    }

    @Override
    public boolean hasPermission(Invocation invocation) {
        return true;
    }

    private void executeReload(CommandSource source) {
        NexusConfig config = configManager.current();
        if (config.settings().requirePermission()
                && !source.hasPermission(config.permissions().adminBypass())
                && !source.hasPermission(config.permissions().reload())) {
            messageService.send(source, "no-permission");
            return;
        }

        ReloadResult result = configManager.reload();
        if (result.successful()) {
            messageService.send(source, "reload-success");
        } else {
            messageService.send(source, "reload-failed");
        }
    }
}
