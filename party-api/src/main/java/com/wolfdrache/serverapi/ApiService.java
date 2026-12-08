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

import static org.bukkit.Bukkit.getServer;

public abstract class ApiService {
    public static GameService getGameService() {
        return setupService(GameService.class);
    }
    public static ReportService getReportService() {
        return setupService(ReportService.class);
    }
    public static RoundService getRoundService() {
        return setupService(RoundService.class);
    }
    public static ConfigurationService getConfigurationService() {
        return setupService(ConfigurationService.class);
    }
    public static CoinService getCoinService() {
        return setupService(CoinService.class);
    }
    public static AchievementService getAchievementService() {
        return setupService(AchievementService.class);
    }
    public static PartyService getPartyService() {
        return setupService(PartyService.class);
    }
    public static FriendsService getFriendsService() {
        return setupService(FriendsService.class);
    }

    private static  <T> T setupService(Class<T> serviceClass) {
        RegisteredServiceProvider<T> rsp =
                getServer().getServicesManager().getRegistration(serviceClass);

        if (rsp == null) {
            return null;
        }

        return rsp.getProvider();
    }
}
