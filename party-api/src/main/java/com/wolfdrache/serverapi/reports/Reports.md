# Reports API quick guide

This module exposes `ReportService` so other plugins can register report categories/reasons and interact with the reports GUI.

## 1) Get the service

```java
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.reports.ReportService;

ReportService reportService = ApiService.getReportService();
if (reportService == null) {
    // Party plugin/API provider is not available yet
    return;
}
```

## 2) Register your own category + reasons

Do this during plugin startup (for example in `onEnable`).

```java
import com.wolfdrache.serverapi.reports.ReportCategory;

ReportCategory cheat = reportService.createCategory("Cheating");
reportService.addReason(cheat, "KillAura");
reportService.addReason(cheat, "AutoClicker");
reportService.addReason(cheat, "Reach");
```

Notes:
- `ReportCategory` normalizes names (spaces become `_`).
- `addReason(...)` returns `false` if the reason already exists (case-insensitive).
- A base/default category exists and can be accessed via `getBaseCategory()`.

## 3) Open the reports moderation GUI

```java
reportService.openReportsGui(player);
```

Notes:
- Player needs permission `reports.manage`.
- If permission is missing, the GUI is not opened (`null` is returned).

## 4) React when the GUI is opened

You can listen to `OpenReportsGuiEvent` to inspect or customize the created inventory.

```java
import com.wolfdrache.serverapi.reports.OpenReportsGuiEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class MyReportsListener implements Listener {
    @EventHandler
    public void onOpenReports(OpenReportsGuiEvent event) {
        // event.getPlayer()
        // event.getInventory()
    }
}
```

## 5) About creating reports programmatically

`ReportService` currently does **not** expose a public `createReport(...)` method in the API module.

That means external plugins can configure categories/reasons and use the moderation GUI, but report creation itself is currently handled by the Party plugin internals (for example command flow).

## 6) Deprecated methods

Avoid these old methods and use the newer API instead:
- `addReason(String category, String reason)`
- `getBaseCategoryName()`
- `openReports(Player player)`
