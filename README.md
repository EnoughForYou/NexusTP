# NexusTP

NexusTP is a Velocity-native teleport plugin for Minecraft proxy networks. It adds a familiar `/tp` command while respecting cross-server state, permissions, vanish visibility, and proxy-side server access rules.

## Features

- `/tp <targetPlayer>` for player-to-player teleportation.
- `/tp <player> <targetPlayer>` for staff-assisted teleportation.
- Cross-server transfer through Velocity `Player#createConnectionRequest`.
- Configurable same-server and cross-server behavior.
- Permission-gated self teleport, other-player teleport, reload, and bypass controls.
- Proxy-side enabled/disabled server lists plus UUID whitelist/blacklist rules.
- Safe visibility-provider abstraction for vanish integrations.
- Runtime config reload via `/nexustp reload`.
- Unit tests for access-control and visibility decisions.

NexusTP does not perform exact backend location teleportation in v1.0. Velocity can move players between backend servers, but exact in-world coordinates require a future companion backend plugin.

## Requirements

- Velocity proxy using the Velocity API `3.4.0` release line.
- Java 17 or newer.

## Build

```bash
./gradlew build
```

The plugin jar is generated at:

```text
build/libs/NexusTP-1.0.0.jar
```

## Installation

1. Stop your Velocity proxy.
2. Copy `build/libs/NexusTP-1.0.0.jar` into the Velocity `plugins/` directory.
3. Start the proxy once to generate:

```text
plugins/NexusTP/config.yml
```

4. Edit the config and run:

```text
/nexustp reload
```

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/tp <targetPlayer>` | Teleport yourself to a target player's backend server. | `nexustp.command.tp` |
| `/tp <player> <targetPlayer>` | Teleport one online player to another online player's backend server. | `nexustp.command.tp.others` |
| `/nexustp reload` | Reload configuration without restarting the proxy. | `nexustp.command.reload` |
| `/nexustp info` | Show plugin information. | none |

## Permissions

| Permission | Purpose |
| --- | --- |
| `nexustp.command.tp` | Use `/tp <targetPlayer>`. |
| `nexustp.command.tp.others` | Use `/tp <player> <targetPlayer>`. |
| `nexustp.command.reload` | Reload NexusTP config. |
| `nexustp.admin.bypass` | Bypass all NexusTP restrictions. |
| `nexustp.bypass.vanish` | See targets hidden by a visibility provider. |
| `nexustp.bypass.whitelist` | Bypass configured whitelist checks. |
| `nexustp.bypass.blacklist` | Bypass configured blacklist checks. |
| `nexustp.bypass.disabled-server` | Bypass enabled/disabled server restrictions. |

## Configuration

Default config:

```yaml
settings:
  language: en_us
  require-permission: true
  allow-cross-server-teleport: true
  allow-same-server-teleport: true
  allow-console-teleport: true
  teleport-timeout-seconds: 10
  check-target-vanish: true
  respect-whitelist: true
  respect-blacklist: true
  exact-location-teleport: false

servers:
  enabled: []
  disabled: []

access-control:
  servers:
    staff:
      whitelist-enabled: true
      whitelist:
        - "00000000-0000-0000-0000-000000000000"
      blacklist: []
```

### Server access rules

- If `servers.enabled` is empty, all servers are allowed unless disabled or blocked by `access-control`.
- If `servers.enabled` contains entries, only those server names allow teleport destinations unless the player has `nexustp.bypass.disabled-server`.
- `access-control.servers.<server>.whitelist` and `blacklist` use player UUIDs.
- Whitelist/blacklist checks use hash sets after config load, so command execution avoids repeated config parsing.

## Vanish support

The v1.0 build includes a visibility-provider abstraction and safe command suggestion filtering. The bundled provider is intentionally no-op because Velocity does not expose a universal vanish state. Future provider modules can hook PremiumVanish, SuperVanish, or LuckPerms metadata without changing command logic.

## Development

```bash
./gradlew test
./gradlew build
```

Project layout:

```text
src/main/java/com/nexustp
  command/       Velocity command handlers
  config/        config loading and immutable config snapshots
  access/        server whitelist/blacklist evaluation
  visibility/    vanish-safe visibility abstraction
  teleport/      teleport/connect service and result model
  message/       Adventure message formatting
```
