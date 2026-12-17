# CoinService quick guide

`CoinService` is the API for reading and changing player coins.
It is registered as a Bukkit service by the Party plugin.

## Get the service

```java
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.coins.CoinService;

CoinService coinService = ApiService.getCoinService();
if (coinService == null) {
    // Party plugin/service not available yet
    return;
}
```

## What you can do

- Read balances:
  - `getCoins(player)` / `getCoinsDouble(player)`
- Check ownership share:
  - `getPercentage(player)` (share of all current coins)
  - `getAllTimePercentage(player)` (share of all-time coins)
- Read global totals:
  - `getCoinsFromAllPlayers()`
  - `getCoinsDoubleFromAllPlayers()`
  - `getAllTimeCoinsFromAllPlayers()`
- Read historical stats:
  - `getSpentCoins(player)` / `getSpentCoinsDouble(player)`
  - `getAllTimeCoins(player)` / `getAllTimeCoinsDouble(player)`
- Change balances:
  - `giveCoins(player, amount)`
  - `spentCoins(player, amount)`
  - `loseCoins(player, amount)`
  - `hasEnoughCoins(player, amount)`

## Mutation behavior

- `giveCoins(...)` adds coins and returns `true`.
- `spentCoins(...)` removes coins only if the player has enough; returns `false` otherwise.
- `loseCoins(...)` forcibly removes coins and returns `true`.

Each successful change fires a `CoinUpdateEvent`:
- `DEPOSIT` when giving coins
- `SPEND` when spending coins
- `LOST` when removing coins

## Listen for updates

```java
import com.wolfdrache.serverapi.coins.CoinUpdateEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class CoinListener implements Listener {
    @EventHandler
    public void onCoinUpdate(CoinUpdateEvent event) {
        switch (event.getUpdateType()) {
            case DEPOSIT:
            case SPEND:
            case LOST:
                // react to change
                break;
        }
    }
}
```

## Notes

- The API uses `OfflinePlayer`, so it works for online and offline players.
- Percentage values are rounded to 2 decimals.
- Coin updates are fired through Bukkit's normal event system.
