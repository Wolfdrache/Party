package com.wolfdrache.party;

import com.wolfdrache.friends.FriendsService;
import com.wolfdrache.leaderboard.LeaderBoardListener;
import com.wolfdrache.party.achievements.*;
import com.wolfdrache.party.api.PartyService;
import com.wolfdrache.party.friends.*;
import com.wolfdrache.party.gamemodes.*;
import com.wolfdrache.party.gamemodes.roundManagement.RoundManager;
import com.wolfdrache.party.general.*;
import com.wolfdrache.party.msg.*;
import com.wolfdrache.party.party.*;
import com.wolfdrache.party.reports.*;
import com.wolfdrache.party.reports.ui.*;
import com.wolfdrache.party.service.*;
import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.achievements.AchievementService;
import com.wolfdrache.serverapi.coins.CoinService;
import com.wolfdrache.serverapi.configuration.ConfigurationService;
import com.wolfdrache.serverapi.gamemodes.*;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundService;
import com.wolfdrache.serverapi.reports.*;

import net.milkbowl.vault.economy.Economy;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class Party extends JavaPlugin {
    private static Party instance;
    public static Party getInstance() {
        return instance;
    }

    private Economy economy;
    
    private CoinManager coinManager;
    private FileManager fileManager;
    private CoinService coinService;

    private PartyService partyService;
    private PartyManager partyManager;

    private FriendsManager friendsManager;
    private FriendsService friendsService;

    private ReportService reportService;
    private ReportManager reportManager;
    private ReportsGui reportsGui;
    private PlayerReportsGui playerReportsGui;
    private ReportManagerGui reportManagerGui;

    private GameService gameService;
    private GameCommandManager gameManager;
    private RoundService roundService;
    private RoundManager roundManager;

    private MsgManager msgManager;

    private ConfigurationService configurationService;
    private ConfigurationManager configurationManager;

    private AchievementManager achievementManager;
    private AchievementService achievementService;

    @Override
    public void onEnable() {
        economy = setupService(Economy.class);
        if (economy == null) {
            getLogger().severe("Vault economy service not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        Party.instance = this;

        this.fileManager = new FileManager(this);
        this.coinManager = new CoinManager(economy, fileManager);

        this.coinService = new CoinServiceImpl(coinManager);

        this.configurationManager = new ConfigurationManager(fileManager);
        this.configurationService = new ConfigurationServiceImpl(configurationManager);

        this.friendsManager = new FriendsManager(fileManager, configurationManager);
        this.friendsService = new FriendsServiceImpl(friendsManager);

        getCommand("friends").setExecutor(new FriendsCommand(friendsManager));
        getServer().getPluginManager().registerEvents(new FriendsListener(friendsManager, configurationManager), this);

        this.partyManager = new PartyManager(configurationManager, friendsManager);
        friendsManager.setPartyManager(partyManager);
        this.partyService = new PartyServiceImpl(partyManager);
        
        getCommand("party").setExecutor(new PartyCommand(partyManager));
        getCommand("partychat").setExecutor(new PartyChatCommand(partyManager));
        getServer().getPluginManager().registerEvents(new PartyListener(partyManager), this);

        this.msgManager = new MsgManager(configurationManager, friendsManager, partyManager);
        getCommand("msg").setExecutor(new MsgCommand(msgManager));

        this.reportManager = new ReportManager(fileManager);
        this.reportService = new ReportServiceImpl(reportManager);
        this.reportManagerGui = new ReportManagerGui(reportManager);
        this.playerReportsGui = new PlayerReportsGui(reportManager, reportManagerGui);
        this.reportsGui = new ReportsGui(reportManager);

        ReportsTeamCommand reportsTeamCommand = new ReportsTeamCommand(reportManager);
        getCommand("report").setExecutor(new ReportCommand(reportManager));
        getCommand("reportsteam").setExecutor(reportsTeamCommand);
        getServer().getPluginManager().registerEvents(reportsGui, this);
        getServer().getPluginManager().registerEvents(playerReportsGui, this);
        getServer().getPluginManager().registerEvents(reportManagerGui, this);
        getServer().getPluginManager().registerEvents(new ReportsCommandHider(), this);

        this.gameManager = new GameCommandManager();
        this.gameService = new GameServiceImpl(gameManager);
        this.roundManager = new RoundManager();
        this.roundService = new RoundServiceImpl(roundManager);

        for (GameService.CommandType commandType : GameService.CommandType.values()) {
            PluginCommand command = getCommand(commandType.name().toLowerCase());
            assert command != null;
            command.setExecutor(new GameCommands(gameManager, commandType));
        }
        GameCmdCategory category = gameService.registerCommandCategory("reports", this);
        gameService.registerCommand(category, GameService.CommandType.ADMIN, reportsTeamCommand, Bukkit.getPluginManager().getPermission("reports.manage"));

        getServer().getPluginManager().registerEvents(new LeaderBoardListener(this), this);

        this.achievementManager = new AchievementManager(fileManager, coinManager);
        this.achievementService = new AchievementServiceImpl(achievementManager);
        getServer().getPluginManager().registerEvents(new AchievemetsListener(achievementManager), this);

        new ApiService(gameService, reportService, roundService, configurationService, coinService, achievementService, partyService, friendsService);
        getLogger().info("Party has been enabled!");
    }

    @Override
    public void onDisable() {
        this.achievementManager.stopCategoryUpdateTask();
        getLogger().info("Party has been disabled!");
    }

    private <T> T setupService(Class<T> serviceClass) {
        RegisteredServiceProvider<T> rsp =
                getServer().getServicesManager().getRegistration(serviceClass);

        if (rsp == null) {
            return null;
        }

        return rsp.getProvider();
    }
}