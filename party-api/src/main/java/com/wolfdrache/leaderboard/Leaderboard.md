# Leaderboard Integration Guide

This document explains how to integrate the leaderboard API into your plugin and how the leaderboard system works internally.

## 1) What you must implement

You **must implement `IPlayerStats` in your own plugin**.

`IPlayerStats` is the contract used by the leaderboard to read a player's score and optional extra text.

```java
public interface IPlayerStats {
	int getPoints();
	String getPointsStatistics();
}
```

- `getPoints()` -> used for sorting players by rank (highest first)
- `getPointsStatistics()` -> shown as extra floating text above the ranked armor stand

Example implementation:

```java
public final class MyPlayerStats implements IPlayerStats {
	private final int points;
	private final int wins;

	public MyPlayerStats(int points, int wins) {
		this.points = points;
		this.wins = wins;
	}

	@Override
	public int getPoints() {
		return points;
	}

	@Override
	public String getPointsStatistics() {
		return "Wins: " + wins;
	}
}
```

## 2) Setup in your plugin

Create the `LeaderBoardManager` with:

1. your `Plugin` instance
2. a function that converts `OfflinePlayer -> IPlayerStats`
3. an initial list of tracked player UUIDs

```java
LeaderBoardManager manager = new LeaderBoardManager(
	plugin,
	offlinePlayer -> myStatsService.loadStats(offlinePlayer.getUniqueId()),
	initialPlayerUuids
);
```

### Alternative: start with all UUIDs currently in cache

If you want to bootstrap the leaderboard using all UUIDs currently known by Bukkit (offline-player cache), use the two-argument constructor:

```java
LeaderBoardManager manager = new LeaderBoardManager(
	plugin,
	offlinePlayer -> myStatsService.loadStats(offlinePlayer.getUniqueId())
);
```

This constructor internally loads all `Bukkit.getOfflinePlayers()` UUIDs as the initial tracked set.

Do not register `LeaderBoardListener` again in your plugin when running with `party-plugin`.
It is already enabled there and protects all leaderboards globally.

The listener protects leaderboard entities from:

- damage
- interaction/manipulation
- teleport side effects
- renaming

## 3) Runtime API you should call

### `onPlayerLoaded(Player player)`

Call this when a player becomes available (for example on join or profile load). It ensures the player is included in leaderboard tracking.

### `updateLeaderboard()`

Call this whenever points change and you want to refresh ranks visually.

What it does:

1. fetches stats for tracked players
2. sorts all tracked players by `getPoints()` (descending)
3. updates/rebinds armor stand slots by rank
4. updates displayed name, score, and stats text

### Optional query helpers

- `getRank(OfflinePlayer)`
- `getPointsOfRank(int rank)`
- `getPlayerAtRank(int rank)`

Use these for commands, GUIs, or placeholders.

## 4) How visual leaderboard rendering works

Each configured rank position is represented by an internal `ArmorstandLB` entry.

For each visible rank, the system uses:

- one armor stand (player head/equipment + rank text)
- one text display entity (extra stats from `getPointsStatistics()`)

Entities are tagged using plugin/rank keys so they can be found and protected reliably.

If an entity is missing or invalid, the system recreates it during updates.

## 5) Configuration (`armorstands.yml`)

Leaderboard positions and visuals are loaded from `armorstands.yml` in your plugin data folder.

Expected data includes rank-based entries such as:

- location
- equipment (armor, hand items)
- pose angles
- `small` flag

If this file is missing or incomplete, ranks cannot be rendered correctly.

## 6) Integration checklist

- Implement `IPlayerStats` in your plugin
- Provide a reliable `OfflinePlayer -> IPlayerStats` mapping
- Initialize `LeaderBoardManager` at plugin startup (with explicit UUID list or cached Bukkit UUIDs)
- Do not register `LeaderBoardListener` manually when using `party-plugin`
- Call `onPlayerLoaded(player)` when players load
- Call `updateLeaderboard()` after score changes
- Ensure `armorstands.yml` is present and valid

## 7) Notes and caveats

- The leaderboard can only display as many places as you configured in `armorstands.yml`.
- `updateLeaderboard()` can be expensive if called too frequently (sorting + entity updates).
- Make sure your stats provider never returns `null` for tracked players.
- When using the cached-UUID constructor, only players known to Bukkit's offline-player cache at startup are included initially.
- `LeaderBoardListener` is already registered by `party-plugin` and protects all leaderboard entities.
