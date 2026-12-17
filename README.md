# Party API Quick Overview

This repository contains the `party-api` module and the `party-plugin` implementation.

## Access Point

Use `ApiService` as the central access point to all API modules via its static getter functions:

- `ApiService.getGameService()`
- `ApiService.getReportService()`
- `ApiService.getRoundService()`
- `ApiService.getConfigurationService()`
- `ApiService.getCoinService()`
- `ApiService.getAchievementService()`
- `ApiService.getPartyService()`
- `ApiService.getFriendsService()`

## Features Available Right Now

- Friends system (requests, accept/decline, friends state updates)
- Party system (party management and party update events)
- Leaderboards (armorstand leaderboards, stats display)
- Coins service (coin storage and coin update events)
- Achievements service (achievement registration and progress)
- Gamemodes service (gamemode registration, commands, stats integration)
- Round management (round lifecycle, round callbacks, round state events)
- Configuration service (configuration registration and access)
- Reports service (report creation flow and report GUI events)

## Important Note About Leaderboards

`LeaderBoardListener` is already registered by `party-plugin` and protects all leaderboards.
You should not register a second protection listener for the same leaderboard entities.

## What You Must Implement In Your Own Plugin

Depending on which modules you use, you still need to provide your own implementations/integrations:

- Implement `IStatsManager` for gamemode stats and leaderboard integration
- Implement `IPlayerStats` for leaderboard-compatible player stats
- Implement `IRound` and `IRoundMode` for round management
- Implement `Achievement.IAchievementType` for custom achievement definitions
- Provide `TabExecutor` command handlers for gamemode command actions (join, leave, start, admin, stats, forcejoin, leaderboard)
- Register round callbacks in `RoundService` (debug, edit, save, spectate, join, leave)
- Register listeners in your plugin when you need event-driven reactions (for example `FriendsUpdateEvent`, `PartyUpdateEvent`, `CoinUpdateEvent`, `OpenReportsGuiEvent`, `RoundStatusUpdateEvent`)

## API Documentation Index (`party-api`)

- `party-api/src/main/java/com/wolfdrache/friends/Friends.md`
- `party-api/src/main/java/com/wolfdrache/leaderboard/Leaderboard.md`
- `party-api/src/main/java/com/wolfdrache/party/api/Party.md`
- `party-api/src/main/java/com/wolfdrache/serverapi/achievements/Achievements.md`
- `party-api/src/main/java/com/wolfdrache/serverapi/coins/Coins.md`
- `party-api/src/main/java/com/wolfdrache/serverapi/configuration/Configuration.md`
- `party-api/src/main/java/com/wolfdrache/serverapi/gamemodes/Gamemodes.md`
- `party-api/src/main/java/com/wolfdrache/serverapi/gamemodes/roundManagement/RoundManagement.md`
- `party-api/src/main/java/com/wolfdrache/serverapi/reports/Reports.md`

