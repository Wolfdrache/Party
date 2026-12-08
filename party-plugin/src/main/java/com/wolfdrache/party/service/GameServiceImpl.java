package com.wolfdrache.party.service;

import java.util.List;
import java.util.function.Function;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.Plugin;

import com.wolfdrache.party.gamemodes.GameCommandManager;
import com.wolfdrache.serverapi.gamemodes.GameCommandTypes;
import com.wolfdrache.serverapi.gamemodes.GameService;

public class GameServiceImpl implements GameService {
    private final GameCommandManager gameCommandManager;

    public GameServiceImpl(GameCommandManager gameCommandManager) {
        this.gameCommandManager = gameCommandManager;
    }

    @Override
    public void registerCommand(Plugin plugin, GameCommandTypes command, TabExecutor executor) {
        gameCommandManager.registerCommand(plugin, command.commandType, executor, null);
    }

    @Override
    public void joinPlugin(Player player, Plugin plugin) {
        gameCommandManager.setPluginForPlayer(player, plugin);
    }

    @Override
    public void leaveGame(Player player, Plugin plugin) {
        gameCommandManager.removePluginForPlayer(player, plugin);
    }
    
    @Override
    public void registerPluginAlias(Plugin plugin, String alias) {
        gameCommandManager.registerPluginAlias(plugin, alias);
    }

    @Override 
    public void registerStatsDisplayItem(Function<OfflinePlayer, ItemStack> itemSupplier) {
        gameCommandManager.registerStatsDisplayItem(itemSupplier);
    }

    @Override
    public List<ItemStack> getStatsItems(OfflinePlayer player) {
        return gameCommandManager.getStatsItems(player);
    }

    @Override
    public void registerCommand(Plugin plugin, GameService.CommandType command, TabExecutor executor) {
        gameCommandManager.registerCommand(plugin, command, executor, null);
    }

    @Override
    public void registerCommand(Plugin plugin, GameService.CommandType command, TabExecutor executor, Permission permission) {
        gameCommandManager.registerCommand(plugin, command, executor, permission);
    }

    @Override
    public void registerCommand(Plugin plugin, CommandType command, TabExecutor executor, String permission) {
        Permission perm = Bukkit.getPluginManager().getPermission(permission);
        gameCommandManager.registerCommand(plugin, command, executor, perm);
    }

    @Override
    public boolean isPlayingAnyGame(Player player) {
        return gameCommandManager.isPlayingAnyGame(player);
    }

    @Override
    public void leaveCurrentGame(Player player) {
        gameCommandManager.leaveCurrentGame(player);
    }

    @Override
    public String getPluginAlias(Plugin plugin) {
        return gameCommandManager.getPluginAlias(plugin);
    }
}
