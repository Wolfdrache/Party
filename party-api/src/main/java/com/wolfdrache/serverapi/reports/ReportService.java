package com.wolfdrache.serverapi.reports;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public interface ReportService {
    void createCategory(String name);
    boolean addReason(String category, String reason);
    String getBaseCategoryName();
    Inventory openReports(Player player);
}
