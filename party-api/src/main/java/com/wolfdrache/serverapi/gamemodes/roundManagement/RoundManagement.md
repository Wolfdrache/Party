# RoundService Integration Guide

This document explains how plugin developers can integrate with `RoundService` to:

- register rounds for a game mode plugin
- register players to rounds
- provide edit/save/debug/spectate/join/leave access points
- trigger join/leave/edit behavior from other plugins

## 1) What you must implement

You must implement both interfaces in your own plugin:

- `IRound`
- `IRoundMode`

`RoundService` works with these interfaces only, so your plugin is responsible for the concrete round and mode logic.

### `IRound`

```java
public interface IRound {
	IRoundMode getRoundMode();
	String getRoundName();
	List<Player> getPlayersInRound();
}
```

### `IRoundMode`

```java
public interface IRoundMode {
	boolean isEdited();
	boolean isWaiting();
	boolean isEnding();
	boolean isRunning();
	String getModeName();
}
```

## 2) Get the service

Use `ApiService` to resolve the current `RoundService` implementation:

```java
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundService;

RoundService roundService = ApiService.getRoundService();
if (roundService == null) {
	// Service not registered yet
	return;
}
```

## 3) Register your plugin in RoundService

Register plugin metadata first. This data is used for UI/display grouping:

```java
roundService.registerPluginData(plugin, Material.DIAMOND_SWORD, "My GameMode");
```

Then register all rounds with a display item:

```java
Map<IRound, Material> rounds = new HashMap<>();
rounds.put(roundOne, Material.GRASS_BLOCK);
rounds.put(roundTwo, Material.SANDSTONE);

roundService.registerAllRoundsForPlugin(plugin, rounds);
```

You can also register one round at a time:

```java
roundService.registerRound(roundOne, Material.GRASS_BLOCK, plugin);
```

## 4) Provide access points (functions)

`RoundService` allows each plugin to register callback functions that are executed by round menus, commands, or other systems.

Available registrations:

- `registerDebugFunction(BiConsumer<Player, IRound>, Plugin)`
- `registerEditFunction(BiConsumer<Player, IRound>, Plugin)`
- `registerSaveFunction(Consumer<IRound>, Plugin)`
- `registerSpectateFunction(BiConsumer<Player, IRound>, Plugin)`
- `registerJoinFunction(BiConsumer<Player, IRound>, Plugin)`
- `registerLeaveFunction(BiConsumer<Player, IRound>, Plugin)`

Example:

```java
roundService.registerEditFunction((player, round) -> {
	// Your map-editor entrypoint for this round
	player.sendMessage("Editing map of round: " + round.getRoundName());
}, plugin);

roundService.registerSaveFunction(round -> {
	// Save map/config/state for this round
}, plugin);

roundService.registerJoinFunction((player, round) -> {
	// Teleport, inventory setup, scoreboards, etc.
}, plugin);

roundService.registerLeaveFunction((player, round) -> {
	// Cleanup and reset player state
}, plugin);
```

## 5) Register players to rounds

Preferred API:

```java
import com.wolfdrache.serverapi.gamemodes.GameCmdCategory;

GameCmdCategory category = new GameCmdCategory("MyGame", plugin);
roundService.registerPlayerToRound(player, selectedRound, category);
```

Deprecated API (scheduled for removal):

```java
roundService.registerPlayerToRound(player, selectedRound, plugin);
```

Remove player from the active round:

```java
roundService.removePlayerFromRound(player);
```

## 6) Join/leave/edit rounds from other plugins

If another plugin has access to a target `IRound`, it can trigger behavior through `RoundService`:

- `executeJoinFunction(player, round)`
- `executeLeaveFunction(player, round)`
- `executeEditFunction(player, round)`
- `executeSaveFunction(round)`
- `executeDebugFunction(player, round)`
- `executeSpectateFunction(player, round)`

This is the recommended cross-plugin entrypoint instead of directly calling internal gamemode classes.

## 7) Useful query APIs

- `getActiveRoundDataForPlayer(player)` -> returns current `RoundData` or `null`
- `getRoundDataForRound(round)` -> returns `RoundData`
- `getRoundsForPlugin(plugin)` -> all rounds of a plugin
- `getRoundsWithDisplayItemForPlugin(plugin)` -> rounds and their menu material
- `getPluginDataForPlugin(plugin)` -> `PluginData` or `null`
- `getAllPluginData()` -> all registered plugin descriptors

`RoundData` gives:

- `getRound()`
- `getDisplayItem()`
- `getPlugin()`

## 8) Round status updates

Listen to `RoundStatusUpdateEvent` if your plugin needs to react to mode transitions:

- `getPlugin()`
- `getRound()`
- `getNewStatus()`
- `getPlayersInRound()`

Typical use cases:

- update UI when a round switches from waiting to running
- sync spectator systems
- trigger analytics/logging per round state

## 9) Integration checklist

- Implement `IRound` and `IRoundMode` in your plugin
- Resolve `RoundService` with `ApiService.getRoundService()`
- Register plugin data and rounds
- Register access-point functions (edit/save/join/leave/etc.)
- Use `registerPlayerToRound(...)` and `removePlayerFromRound(...)` for lifecycle
- Use execute methods for cross-plugin interactions
- Optionally listen to `RoundStatusUpdateEvent`

---

### Note

This part of the API is still a work in progress. Support and integration for `GameService` will also be improved further in the future.
