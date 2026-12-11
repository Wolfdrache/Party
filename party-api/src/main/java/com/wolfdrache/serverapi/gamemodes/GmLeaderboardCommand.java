package com.wolfdrache.serverapi.gamemodes;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.leaderboard.IPlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GmLeaderboardCommand implements TabExecutor {
    private final IStatsManager statsManager;
    private final String gameTitle;

    public GmLeaderboardCommand(IStatsManager statsManager, String gameTitle) {
        this.statsManager = statsManager;
        this.gameTitle = gameTitle;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        if (args.length == 0) {
            sendLeaderboard(player, null);
        } else {
            OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(args[0]);
            if (targetPlayer.hasPlayedBefore() || targetPlayer.isOnline()) {
                sendLeaderboard(player, targetPlayer);
            } else {
                player.sendMessage("§cDer Spieler wurde nicht gefunden.");
            }
        }
        return true;
    }

    private void sendLeaderboard(Player player, @Nullable OfflinePlayer searchedPlayer) {
        int startRank = 1;
        int highlightedRank = -1;
        if (searchedPlayer != null) {
            highlightedRank = statsManager.getRankForPlayer(searchedPlayer);
            startRank = Math.max(1, highlightedRank - 2);
        }
        player.sendMessage("§8§m------------------------------");
        player.sendMessage(startRank == 1 ? "§6Top 5 Spieler für: " + gameTitle : "§6Rangliste für: " + gameTitle);
        player.sendMessage("§8§m------------------------------");

        for (int i = 0; i < 5; i++) {
            int currentRank = startRank + i;
            OfflinePlayer topPlayer = statsManager.getPlayerAtRank(currentRank);
            boolean highlight = currentRank == highlightedRank;
            String rankPrefix = highlight ? "§e§l" : "§e";
            String separator = highlight ? "§7§l: " : "§7: ";
            String pointsPrefix = highlight ? "§6§l" : "§6";
            if (topPlayer != null) {
                IPlayerStats stats = statsManager.getPlayerStats(topPlayer);
                player.sendMessage(rankPrefix + currentRank + ": " + Helper.getRankDisplayName(topPlayer) + separator + pointsPrefix + Helper.formatNumber(stats.getPoints()));
            } else {
                player.sendMessage(rankPrefix + currentRank + ": " + "§7...: " + pointsPrefix + "...");
            }
        }
        player.sendMessage("§8§m------------------------------");
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                .map(OfflinePlayer::getName)
                .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                .toList();
        }
        return List.of();
    }
}
