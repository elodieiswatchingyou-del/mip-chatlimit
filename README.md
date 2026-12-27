# MiP-ChatLimit

A minimal Paper 1.21.1 plugin that limits player chat visibility by distance.

## What it limits

- Normal player chat: only players within the configured distance in the same world receive it.
- Plugin-generated dialogue: other plugins can use the public `broadcastNear(Player, Component)` or `broadcastNear(Player, String)` API to send a line only to players near its source player. The source's current position is checked for every line, so the range follows the source as they move.
- No client-side mod required.

## Important limitation

Paper does not provide a universal event for every plugin calling `Player.sendMessage()`. A plugin that sends messages directly to individual players bypasses the normal chat event, so MiP-ChatLimit cannot transparently identify the original speaker and filter that message by distance.

For plugin-generated dialogue to be distance-limited, that plugin must route its broadcast through MiP-ChatLimit's public `broadcastNear` API. MiP-Lore already has this integration in its current version. This does not require MiP-ChatLimit to modify or depend on MiP-Lore.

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

1. Download the latest **MiP-ChatLimit** artifact from the repository's [Actions](https://github.com/elodieiswatchingyou-del/mip-chatlimit/actions) page.
2. Extract the ZIP and put the JAR in the server's `plugins` folder.
3. Restart the server.

## Commands

- `/chatlimit reload` — reload the distance setting (requires `mipchatlimit.admin`, default: op).

## Integration API

Other plugins can call the API at runtime without adding a compile-time dependency:

```java
Plugin plugin = Bukkit.getPluginManager().getPlugin("MiP-ChatLimit");
if (plugin != null && plugin.isEnabled()) {
    Method method = plugin.getClass().getMethod(
        "broadcastNear", Player.class, Component.class
    );
    method.invoke(plugin, sourcePlayer, message);
}
```
