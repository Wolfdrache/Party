package com.wolfdrache.party.service;

import com.wolfdrache.serverapi.reports.ReportCategory;
import org.bukkit.entity.Player;

import com.wolfdrache.party.general.MessageHelper;
import com.wolfdrache.party.reports.ReportManager;
import com.wolfdrache.party.reports.ui.ReportsGui;
import com.wolfdrache.serverapi.reports.ReportService;
import org.bukkit.inventory.Inventory;

public class ReportServiceImpl implements ReportService {
    private final ReportManager reportManager;

    public ReportServiceImpl(ReportManager reportManager) {
        this.reportManager = reportManager;
    }

    @Override
    public ReportCategory createCategory(String name) {
        return reportManager.createCategory(name);
    }

    @Override
    public boolean addReason(ReportCategory category, String reason) {
        return reportManager.addReason(category, reason);
    }

    @Override
    public ReportCategory getBaseCategory() {
        return reportManager.getBaseReportCategory();
    }

    @Override
    public boolean addReason(String category, String reason) {
        ReportCategory reportCategory = reportManager.getReportCategory(category);
        if (reportCategory == null) return false;
        return reportManager.addReason(reportCategory, reason);
    }

    @Override
    public String getBaseCategoryName() {
        return reportManager.getBaseCategoryName();
    }

    @Override 
    public Inventory openReports(Player player) {
        return openReportsGui(player);
    }

    @Override
    public Inventory openReportsGui(Player player) {
        if (!player.hasPermission("reports.manage")) {
            MessageHelper.sendMessage(player, MessageHelper.Type.REPORT, "§cDu kannst keine Reports verwalten.");
            return null;
        }
        return ReportsGui.open(player);
    }
}
