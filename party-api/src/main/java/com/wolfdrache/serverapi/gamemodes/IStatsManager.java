package com.wolfdrache.serverapi.gamemodes;

import com.wolfdrache.leaderboard.IPlayerStats;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public interface IStatsManager {
    void showPlayerStats(Player player, OfflinePlayer target);
    IPlayerStats getPlayerStats(OfflinePlayer target);
    void updateLeaderboard();
    void despawnArmorstands();
    void savePlayerStats(Player player, boolean removeAfter);
    int getRankForPlayer(OfflinePlayer target);
    OfflinePlayer getPlayerAtRank(int rank);
    int getPointsForRank(int rank);
}
