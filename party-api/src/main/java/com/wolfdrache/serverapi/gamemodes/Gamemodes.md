# Gamemodes Integration Guide

This guide explains how to use `GameService` to register gamemode commands, how to implement your own command handlers, and how to use the ready-made `GmStatsCommand` and `GmLeaderboardCommand`.

## Get the service

Use `ApiService` to resolve the current `GameService` implementation:

```java
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.gamemodes.GameService;

GameService gameService = ApiService.getGameService();
if (gameService == null) {
    // Service is not registered yet
    return;
}
```

## 1) Command registration versions

`GameService` currently exposes two registration styles:

- Deprecated plugin-based registration (`registerCommand(Plugin, ...)`)
- Recommended category-based registration (`registerCommand(GameCmdCategory, ...)`)

Use the category-based API for new code.

## 2) Recommended flow (category-based)

### Step 1: Create a command category

A category groups one gamemode name with one plugin instance.

```java
GameCmdCategory category = gameService.registerCommandCategory("Paintball", plugin);
// or:
GameCmdCategory category = gameService.registerCommandCategory(plugin);
```

### Step 2: Register command executors

All commands are registered with a Bukkit `TabExecutor`.

```java
gameService.registerCommand(category, GameService.CommandType.JOIN, new PaintballJoinCommand());
gameService.registerCommand(category, GameService.CommandType.START, new PaintballStartCommand(), "paintball.start");
```

Permission overloads:

- `registerCommand(category, type, executor)`
- `registerCommand(category, type, executor, String permission)`
- `registerCommand(category, type, executor, Permission permission)`

## 3) Available command types

`GameService.CommandType`:

- `JOIN`
- `LEAVE`
- `START`
- `ADMIN`
- `STATS`
- `FORCEJOIN`
- `LEADERBOARD`

Each type has a `requiresPlugin` flag in the enum.

Legacy enum `GameCommandTypes` exists for deprecated registration paths only.

## 4) Built-in usable commands

## `GmStatsCommand`

Use this if you want a ready `/stats` style command.

Constructor:

```java
new GmStatsCommand(IStatsManager statsManager)
```

Behavior:

- No args: shows stats of the executing player
- One arg: shows stats for the given player name
- Tab complete: online player names
- Internally calls `statsManager.showPlayerStats(viewer, target)`

Registration example:

```java
gameService.registerCommand(category, GameService.CommandType.STATS, new GmStatsCommand(statsManager));
```

## `GmLeaderboardCommand`

Use this for a ready leaderboard command with top-list output.

Constructor:

```java
new GmLeaderboardCommand(IStatsManager statsManager, String gameTitle)
```

Behavior:

- No args: shows top 5 entries
- One arg (`<player>`): shows ranking section around that player
- Tab complete: online player names

Registration example:

```java
gameService.registerCommand(
    category,
    GameService.CommandType.LEADERBOARD,
    new GmLeaderboardCommand(statsManager, "§4Paintball")
);
```

## 5) `IStatsManager` must be implemented by your plugin

You must provide your own implementation of `IStatsManager`.

Core methods you need for command usage:

```java
void showPlayerStats(Player player, OfflinePlayer target);
IPlayerStats getPlayerStats(OfflinePlayer target);
void despawnArmorstands();
LeaderBoardManager getLeaderBoardManager();
```

## 6) `IPlayerStats` must also be implemented by your plugin

`IStatsManager#getPlayerStats(...)` returns `IPlayerStats`, so you also need your own `IPlayerStats` model.

```java
public interface IPlayerStats {
    int getPoints();
    String getPointsStatistics();
}
```

For full leaderboard setup and lifecycle details, see:

- `party-api/src/main/java/com/wolfdrache/leaderboard/Leaderboard.md`

## 7) Minimal integration example

```java
public void registerGamemodeCommands(GameService gameService, Plugin plugin, IStatsManager statsManager) {
    GameCmdCategory category = gameService.registerCommandCategory("Paintball", plugin);

    gameService.registerCommand(category, GameService.CommandType.STATS, new GmStatsCommand(statsManager));

    gameService.registerCommand(
        category,
        GameService.CommandType.LEADERBOARD,
        new GmLeaderboardCommand(statsManager, "§4Paintball")
    );

    gameService.registerCommand(category, GameService.CommandType.JOIN, new PaintballJoinCommand());
    gameService.registerCommand(category, GameService.CommandType.LEAVE, new PaintballLeaveCommand());
    gameService.registerCommand(category, GameService.CommandType.START, new PaintballStartCommand(), "paintball.start");
}
```

This setup gives you:

- ready stats and leaderboard commands
- your own gamemode-specific join/leave/start/admin logic
- one command category to group all command variants for that gamemode
 
Implementation-support with RoundService still in progress.
