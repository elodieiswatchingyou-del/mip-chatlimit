# MiP-ChatLimit

A minimal Paper plugin that limits player chat visibility by distance.

## Features

- Player chat is visible only to players within the configured distance.
- Players in different worlds never see each other's chat.
- Includes an optional integration with **MiP-Lore** playback. When an administrator starts a MiP-Lore dialogue, each line is visible only to players within range of the administrator who started it.
- No voice chat, chat channels, bubbles, formatting systems, or client-side mod required.

## Requirements

- Paper 1.21.1
- Java 21

## Configuration

`plugins/MiP-ChatLimit/config.yml`

```yaml
distance: 100
```

The default range is 100 blocks. Change the value and run `/chatlimit reload`.

## Installation

1. Build the project with Gradle.
2. Put `MiP-ChatLimit-1.0.0.jar` in the server's `plugins` folder.
3. Restart the server.

For MiP-Lore dialogue distance limiting, also update MiP-Lore to the version with MiP-ChatLimit integration. Install both plugins; no extra setup is needed.

## Commands

- `/chatlimit reload` — reload the distance setting (requires `mipchatlimit.admin`, default: op).
