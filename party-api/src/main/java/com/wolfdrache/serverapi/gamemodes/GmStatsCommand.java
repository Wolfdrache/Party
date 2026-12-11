package com.wolfdrache.serverapi.gamemodes;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.List;

public class GmStatsCommand implements TabExecutor {
    private final IStatsManager statsManager;

    public GmStatsCommand(IStatsManager statsManager) {
        this.statsManager = statsManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be executed by a player.");
            return true;
        }
        OfflinePlayer targetPlayer;
        if (args.length == 0) {
            targetPlayer = player;
        } else {
            targetPlayer = player.getServer().getOfflinePlayer(args[0]);
        }
        statsManager.showPlayerStats(player, targetPlayer);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .toList();
        }
        return List.of(); // Return an empty list if no tab completion is needed
    }
}

