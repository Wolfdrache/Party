package com.wolfdrache.serverapi.gamemodes;

import com.wolfdrache.leaderboard.IPlayerStats;
import com.wolfdrache.leaderboard.LeaderBoardManager;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public interface IStatsManager {
    void showPlayerStats(Player player, OfflinePlayer target);
    IPlayerStats getPlayerStats(OfflinePlayer target);
    void despawnArmorstands();
    LeaderBoardManager getLeaderBoardManager();
}
