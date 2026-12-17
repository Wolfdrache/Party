package com.wolfdrache.serverapi;

import com.wolfdrache.friends.FriendsService;
import com.wolfdrache.party.api.PartyService;
import com.wolfdrache.serverapi.achievements.AchievementService;
import com.wolfdrache.serverapi.coins.CoinService;
import com.wolfdrache.serverapi.configuration.ConfigurationService;
import com.wolfdrache.serverapi.gamemodes.GameService;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundService;
import com.wolfdrache.serverapi.reports.ReportService;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.jetbrains.annotations.NotNull;

import static org.bukkit.Bukkit.getServer;

public class ApiService {
    private static GameService gameService;
    private static ReportService reportService;
    private static RoundService roundService;
    private static ConfigurationService configurationService;
    private static CoinService coinService;
    private static AchievementService achievementService;
    private static PartyService partyService;
    private static FriendsService friendsService;

    public ApiService (GameService gameService,
                       ReportService reportService,
                       RoundService roundService,
                       ConfigurationService configurationService,
                       CoinService coinService,
                       AchievementService achievementService,
                       PartyService partyService,
                       FriendsService friendsService) {
        ApiService.gameService = gameService;
        ApiService.reportService = reportService;
        ApiService.roundService = roundService;
        ApiService.configurationService = configurationService;
        ApiService.coinService = coinService;
        ApiService.achievementService = achievementService;
        ApiService.partyService = partyService;
        ApiService.friendsService = friendsService;
    }

    public static @NotNull GameService getGameService() {
        return gameService;
    }
    public static @NotNull ReportService getReportService() {
        return reportService;
    }
    public static @NotNull RoundService getRoundService() {
        return roundService;
    }
    public static @NotNull ConfigurationService getConfigurationService() {
        return configurationService;
    }
    public static @NotNull CoinService getCoinService() {
        return coinService;
    }
    public static @NotNull AchievementService getAchievementService() {
        return achievementService;
    }
    public static @NotNull PartyService getPartyService() {
        return partyService;
    }
    public static @NotNull FriendsService getFriendsService() {
        return friendsService;
    }
}
