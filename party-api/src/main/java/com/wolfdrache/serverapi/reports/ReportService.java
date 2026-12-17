package com.wolfdrache.serverapi.reports;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public interface ReportService {
    @Deprecated (forRemoval = true)
    boolean addReason(String category, String reason);
    @Deprecated (forRemoval = true)
    String getBaseCategoryName();
    @Deprecated (forRemoval = true)
    Inventory openReports(Player player);

    ReportCategory createCategory(String name);
    boolean addReason(ReportCategory category, String reason);
    ReportCategory getBaseCategory();
    Inventory openReportsGui(Player player);
}
