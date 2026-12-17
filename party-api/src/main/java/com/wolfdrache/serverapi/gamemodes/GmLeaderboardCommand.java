package com.wolfdrache.serverapi.gamemodes;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.leaderboard.IPlayerStats;
import com.wolfdrache.leaderboard.LeaderBoardManager;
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
        LeaderBoardManager lbManager = statsManager.getLeaderBoardManager();
        if (searchedPlayer != null) {
            highlightedRank = lbManager.getRank(searchedPlayer);
            startRank = Math.max(1, highlightedRank - 2);
        }
        String border = "§8§m------------------------------";
        player.sendMessage(border);
        player.sendMessage(startRank == 1 ? "§6Top 5 Spieler für: " + gameTitle : "§6Rangliste für: " + gameTitle);
        player.sendMessage(border);

        for (int i = 0; i < 5; i++) {
            int currentRank = startRank + i;
            OfflinePlayer topPlayer = lbManager.getPlayerAtRank(currentRank);
            String message;
            int points = 0;
            String playerName = "§cNiemand";
            String statisticPoints = "0.00";
            if (topPlayer != null) {
                IPlayerStats stats = statsManager.getPlayerStats(topPlayer);
                points = stats.getPoints();
                playerName = Helper.getPlayerRankName(topPlayer);
                statisticPoints = stats.getPointsStatistics();
            }
            message = "§e" + currentRank + "§7: " + playerName + "§7: §6" + Helper.formatNumber(points) + " §8(§7" + statisticPoints + "§8)";
            if (currentRank == highlightedRank) message = Helper.makeBold(message);
            player.sendMessage(message);
        }
        player.sendMessage(border);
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
