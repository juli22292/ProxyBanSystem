# ProxyBanSystem

Cross-platform MySQL ban and punishment system for Minecraft servers and networks.

ProxyBanSystem is a cross-platform ban and punishment plugin for Minecraft networks. The same built JAR can run on proxy platforms and server platforms, while all active bans, lookup data, and registered player names are stored in one shared MySQL database.

**PacketEvents only for Console Errors needed!**
[PacketEvents](https://modrinth.com/plugin/packetevents)

## Compatibility

One JAR is designed to run on:

- Velocity
- BungeeCord
- Waterfall
- Spigot
- Paper
- Purpur
- Folia
- Leaf
- Sponge

Waterfall uses the BungeeCord loader. Spigot, Paper, Purpur, Folia, Leaf, and Bukkit-compatible forks use the Bukkit/Spigot loader. Folia support is marked with `folia-supported: true` in `plugin.yml`, and kicks are scheduled on the player's region thread when running on Folia.

### Supported Minecraft Versions

For non-proxy Bukkit-based servers, the plugin is built for one shared JAR across:

- Minecraft Java `1.20.x`
- Minecraft Java `1.21.x`
- Minecraft Java `26.1.x`, `26.2.x`, and `26.3` (latest)

The Bukkit loader declares `api-version: '1.20'` as its minimum, and the project compiles against Spigot API `26.3-R0.1-SNAPSHOT`. Only API methods that exist since 1.20 are used, so the same JAR loads on old and new Bukkit-compatible platforms such as Paper, Purpur, Folia, and Leaf.

### Platform API Versions

ProxyBanSystem 4.5 is built against the newest platform APIs:

| Platform | Built against | Notes |
| --- | --- | --- |
| Paper / Purpur / Folia / Leaf / Spigot | Spigot API `26.3-R0.1-SNAPSHOT` | Minecraft 26.3, server needs Java 25 |
| Velocity | Velocity API `4.3.1` | Velocity 4.x needs Java 25; Velocity 3.4+ also works |
| BungeeCord / Waterfall | BungeeCord API `26.1-R0.1-SNAPSHOT` | Waterfall is end-of-life, BungeeCord is recommended |
| Sponge | SpongeAPI `21.0.0-SNAPSHOT` | SpongeAPI line for Minecraft 26.3 |

## Features

- Ban players by name or UUID
- Unban players by name or UUID
- Automatic login check for banned players
- Automatic kick when an online player gets banned
- Temporary and permanent bans
- Fully configurable ban reasons with custom durations
- Fallback ban reason for unknown/custom reasons
- Customizable ban screen through `messages.yml`
- Customizable plugin messages and formats
- Built-in language switch with English as the default and German as an optional preset
- Ban and unban broadcasts for staff members
- Lookup system for ban status, UUID, ban count, unban count, reasons, executors, and history
- Remove single ban reasons from a player's lookup history
- Remove the full lookup history of a player
- List all active bans
- Whitelist players so they cannot be banned
- MySQL player registry for offline lookups and tab completion
- Local `bannedplayers.json` for additional stored history/display data
- Reload commands for config and messages
- Tab completion for players, ban reasons, and admin subcommands
- Shared core logic for all supported platforms

## Installation

1. Build the project:

```powershell
mvn clean package
```

2. Put `target/proxybansystem-4.5.jar` into the correct plugin folder:

- Velocity: proxy `plugins` folder
- BungeeCord/Waterfall: proxy `plugins` folder
- Spigot/Paper/Purpur/Folia/Leaf/Bukkit-compatible forks: server `plugins` folder
- Sponge: Sponge `plugins` folder

3. Start the server or proxy once to generate the files.

4. Open `config.yml` and enter your MySQL connection data.

5. Restart the server/proxy or run `/adminpunish reload`.

## Requirements

- Java 17 or newer at runtime (the plugin is compiled to Java 17 bytecode)
- JDK 25 or newer and Maven for building from source
- MySQL 8.0 or newer (or a compatible MariaDB server)
- A server or proxy running one of the supported platforms

Use the Java runtime required by your server software. The plugin itself is compiled for Java 17 bytecode so it can also load on older 1.20.x server lines that still run on Java 17, while newer server versions can run it on their newer Java runtime. Minecraft Java 26.x servers (Paper 26.3) and Velocity 4.x require Java 25; the plugin runs there because Java runtimes are backward-compatible with Java 17 bytecode.

Building requires JDK 25 because the 26.3 platform APIs are compiled for Java 25. The Maven build checks this automatically.

Bundled libraries (Gson, SnakeYAML, MySQL Connector/J) are relocated to `proxyBanSystem.libs` inside the JAR, so they cannot conflict with the versions shipped by the server or proxy.

The plugin automatically creates these MySQL tables when the connection works:

- `bans`
- `punishment_history`
- `player_registry`

## Files

### `config.yml`

Contains technical settings:

- Prefix and ban title
- Ban/unban broadcast prefixes
- MySQL host, port, database, user, password, and JDBC parameters

Default generated prefixes use the `»` separator and are written as UTF-8:

```yaml
settings:
  prefix: "&8[&c&lBANSYSTEM&r&8] &8» "
  ban-broadcast-prefix: "&c&lBAN &8» "
  unban-broadcast-prefix: "&a&lUNBAN &8» "
```

If an older generated config still uses the previous `>` separator for these exact default prefixes, the plugin normalizes it back to the `»` style at runtime.

### `messages.yml`

Contains all user-facing and gameplay settings:

- Active language selection
- Command names
- Subcommand names
- Messages
- Lookup formats
- Ban screen format
- Broadcast formats
- Duration labels
- Ban reasons
- Whitelist

Language is selected at the top of `messages.yml`:

```yaml
settings:
  language: "en"
```

Available built-in values:

- `en` for English
- `de` for German

English is the default. The language presets are stored under the `languages:` section, so server owners can edit both English and German text in one file.

### `bannedplayers.json`

Stores additional local ban history/display data in the plugin data folder. Active bans are still stored in MySQL.

## Commands

Command names can be changed in `messages.yml`. These are the default commands:

| Command | Usage | Description |
| --- | --- | --- |
| `/punish <player/uuid> <reason>` | Ban a player | Uses a configured ban reason or the fallback reason |
| `/unpunish <player/uuid>` | Unban a player | Removes the active ban from MySQL |
| `/lookup <player/uuid>` | Show ban information | Shows status, counts, reasons, executors, unbans, and dates |
| `/lookupremove <player/uuid>` | List stored ban reasons | Shows numbered reasons that can be removed |
| `/lookupremove <player/uuid> <number/reason>` | Remove one stored ban reason | Updates history and the active reason if needed |
| `/lookupfullremove <player/uuid>` | Delete full lookup history | Removes all punishment history entries for the player |
| `/punishment listallbans` | List active bans | Shows all currently banned players from MySQL |
| `/punishment reload` | Reload config | Reloads `config.yml` and `messages.yml` |
| `/punishment whitelist add <player>` | Add whitelist entry | The player can no longer be banned |
| `/punishment whitelist remove <player>` | Remove whitelist entry | The player can be banned again |
| `/adminpunish help` | Show help | Shows the admin help from `messages.yml` |
| `/adminpunish reload` | Reload config | Reloads `config.yml` and `messages.yml` |

## Permissions

| Permission | Description |
| --- | --- |
| `punishsystem.admin.use` | Allows use of admin, ban, unban, lookup, and management commands |
| `punishsystem.admin.seebans` | Receives ban and unban broadcasts |

The console can run management commands without player permissions.

## Ban Reasons And Durations

Ban reasons are configured in `messages.yml` under `ban-reasons`:

```yaml
ban-reasons:
  hacking:
    display: "&cHacking"
    duration: "7d"
  hausverbot:
    display: "&4HAUSVERBOT"
    duration: "permanent"
```

Supported duration values:

- `ms` for milliseconds
- `s` for seconds
- `m` for minutes
- `h` for hours
- `d` for days
- `permanent`, `perm`, `dauerhaft`, or `-1` for permanent bans

Examples:

- `15m`
- `2h`
- `7d`
- `permanent`

If a reason does not exist in `ban-reasons`, `default-ban-reason` is used.

## Whitelist

Whitelisted players cannot be banned. Entries can be names or UUIDs.

In `messages.yml`:

```yaml
whitelist:
  - Julian1657
```

With commands:

```text
/punishment whitelist add <player>
/punishment whitelist remove <player>
```

## Platform Notes

- On Velocity, BungeeCord, and Waterfall, the plugin runs as a proxy plugin.
- On Spigot, Paper, Purpur, Folia, Leaf, and Bukkit-compatible forks, the plugin runs as a server plugin.
- For Bukkit-based non-proxy servers, the supported Minecraft target lines are `1.20.x`, `1.21.x`, and `26.1.x` up to `26.3`.
- On Sponge, the plugin runs as a Sponge plugin with Sponge metadata.
- For network-wide bans, use the same MySQL database on all instances.
- If the plugin runs on multiple servers/proxies at the same time, all instances read and write the same MySQL bans.

## Build

```powershell
mvn clean package
```

Output:

```text
target/proxybansystem-4.5.jar
```

Every push to GitHub is also built automatically by GitHub Actions (`.github/workflows/build.yml`) with JDK 25; the built JAR is attached to each workflow run as an artifact.

The JAR contains loader files for all supported platforms:

- `velocity-plugin.json`
- `bungee.yml`
- `plugin.yml`
- `META-INF/sponge_plugins.json`
