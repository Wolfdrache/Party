package com.wolfdrache.party.reports;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.wolfdrache.serverapi.reports.ReportCategory;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.party.general.FileManager;
import com.wolfdrache.party.general.MessageHelper;
import com.wolfdrache.serverapi.reports.ReportModel;

public class ReportManager {
    private final String baseReportCategoryStrg = "general";
    private final ReportCategory baseReportCategory;

    private final FileManager fileManager;

    private final List<ReportModel> reports;
    private final Map<OfflinePlayer, PlayerReports> playerReports = new HashMap<>();
    private final Map<String, ReportCategory> reportCategories = new HashMap<>();
    private final Map<ReportCategory, Set<String>> categoryReasons = new HashMap<>();

    public ReportManager(FileManager fileManager) {
        this.fileManager = fileManager;
        this.reports = fileManager.getReports();
        initializePlayerReports();
        this.baseReportCategory = new ReportCategory(baseReportCategoryStrg);
        reportCategories.put(baseReportCategoryStrg, baseReportCategory);
        categoryReasons.put(baseReportCategory, getReasons(baseReportCategory));
    }

    private void initializePlayerReports() {
        for (ReportModel report : reports) {
            OfflinePlayer reportedPlayer = report.reportedPlayer;
            OfflinePlayer reporter = report.reporter;
            playerReports.computeIfAbsent(reportedPlayer, _ -> new PlayerReports(reportedPlayer));
            playerReports.computeIfAbsent(reporter, _ -> new PlayerReports(reporter));
            if (report.operator == null) {
                playerReports.get(reportedPlayer).receivedReportsOpen.add(report);
            } else {
                playerReports.get(reportedPlayer).receivedReportsClosed.add(report);
            }
            playerReports.get(reporter).madeReports.add(report);
        }
    }

    public void saveAllReports() {
        fileManager.saveReports(reports);
    }

    public void deleteReport(ReportModel report) {
        if (report == null) {
            return;
        }
        reports.remove(report);
        fileManager.deleteReport(report);
        OfflinePlayer reportedPlayer = report.reportedPlayer;
        OfflinePlayer reporter = report.reporter;
        if (playerReports.containsKey(reportedPlayer)) {
            playerReports.get(reportedPlayer).receivedReportsOpen.remove(report);
            playerReports.get(reportedPlayer).receivedReportsClosed.remove(report);
        }
        if (playerReports.containsKey(reporter)) {
            playerReports.get(reporter).madeReports.remove(report);
        }
    }

    public void updateReport(ReportModel report) {
        if (report == null) {
            return;
        }
        fileManager.updateReport(report);
    }

    public void createReport(OfflinePlayer reported, OfflinePlayer reporter, String category, String reason, String message) {
        int id = fileManager.getNextReportId();
        String timestamp = Instant.now().atZone(ZoneId.of("Europe/Berlin")).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
        ReportModel report = new ReportModel(id, reported, reporter, category, reason, message, timestamp);
        reports.add(report);
        updateReport(report);

        playerReports.computeIfAbsent(reported, _ -> new PlayerReports(reported));
        playerReports.computeIfAbsent(reporter, _ -> new PlayerReports(reporter));
        playerReports.get(reported).receivedReportsOpen.add(report);
        playerReports.get(reporter).madeReports.add(report);

        List<Player> onlineOperators = new ArrayList<>(Bukkit.getOnlinePlayers().stream().filter(p -> p.hasPermission("reports.manage")).toList());
        for (Player operator : onlineOperators) {
            MessageHelper.sendMessage(operator, MessageHelper.Type.REPORT, "§8Neuer Report von §7" + Helper.getPlayerRankName(reporter) + "§8 für §c" + Helper.getPlayerRankName(reported));
            MessageHelper.sendMessage(operator, MessageHelper.Type.REPORT, "§8Kategorie: §7" + category + " §8 Grund: §7" + reason);
        }
    }

    public void closeReports(OfflinePlayer reported, Player operator, String conclusion) {
        if (!playerReports.containsKey(reported)) {
            return;
        }
        PlayerReports reportsForPlayer = playerReports.get(reported);
        for (ReportModel report : new ArrayList<>(reportsForPlayer.receivedReportsOpen)) {
            closeReport(report, operator, conclusion);
        }
    }

    public String getBaseCategoryName() {
        return baseReportCategoryStrg;
    }
    public ReportCategory getBaseReportCategory() {
        return baseReportCategory;
    }

    public boolean addReason(ReportCategory category, String reason) {
        Set<String> categoryReasonsSet = categoryReasons.computeIfAbsent(category, _ -> new HashSet<>(List.of("Custom")));
        if (categoryReasonsSet.stream().anyMatch(r -> r.compareToIgnoreCase(reason) == 0)) return false;
        categoryReasonsSet.add(reason);
        return true;
    }

    public Set<String> getReasons(ReportCategory category) {
        return categoryReasons.getOrDefault(category, new HashSet<>(List.of("Custom")));
    }

    public ReportCategory createCategory(String name) {
        ReportCategory category = getReportCategory(name);
        if (category != null) return category;
        category = new ReportCategory(name);
        reportCategories.put(name, category);
        return category;
    }

    public ReportCategory getReportCategory(String category) {
        Optional<String> key = reportCategories.keySet().stream().filter(c -> c.equalsIgnoreCase(category)).findFirst();
        return key.map(reportCategories::get).orElse(null);
    }

    public List<String> getReportCategoryNames() {
        return new ArrayList<>(reportCategories.keySet());
    }

    public Map<OfflinePlayer, PlayerReports> getAllReports() {
        return playerReports;
    }

    public ReportModel getReportById(int reportId) {
        for (ReportModel report : reports) {
            if (report.getId() == reportId) {
                return report;
            }
        }
        return null;
    }

    public void closeReport(ReportModel report, Player player, String message) {
        if (report == null) return;
        if (report.operator != null) {
            MessageHelper.sendMessage(player, MessageHelper.Type.REPORT, "§8Dieser Report wurde bereits von §7" + Helper.getPlayerRankName(report.operator) + "§8 bearbeitet.");
            return;
        }
        report.operator = player;
        report.conclusion = message;
        report.handledTimestamp = Instant.now().atZone(ZoneId.of("Europe/Berlin")).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
        OfflinePlayer reporter = report.reporter;
        if (reporter.isOnline()) {
            Player reporterPlayer = Bukkit.getPlayer(reporter.getUniqueId());
            assert reporterPlayer != null;
            MessageHelper.sendMessage(reporterPlayer, MessageHelper.Type.REPORT, "§8Dein Report an §c" + Helper.getPlayerRankName(report.reportedPlayer) + "§8 wurde bearbeitet.");
        }
        OfflinePlayer reported = report.reportedPlayer;
        PlayerReports reportsForPlayer = playerReports.get(reported);
        if (reportsForPlayer != null) {
            reportsForPlayer.receivedReportsOpen.remove(report);
            reportsForPlayer.receivedReportsClosed.add(report);
        }
        updateReport(report);
    }

    public PlayerReports getPlayerReports(OfflinePlayer player) {
        return playerReports.get(player);
    }

    public boolean hasReason(ReportCategory reportCategory, String reason) {
        return getReasons(reportCategory).stream().anyMatch(r -> r.equalsIgnoreCase(reason));
    }
}
