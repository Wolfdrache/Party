package com.wolfdrache.party.service;

import java.util.List;
import java.util.function.Function;

import com.wolfdrache.serverapi.gamemodes.GameCmdCategory;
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
        GameCmdCategory category = gameCommandManager.getCategoryForPlugin(plugin);
        registerCommand(category, command.commandType, executor);
    }

    @Override
    public void joinPlugin(Player player, Plugin plugin) {
        GameCmdCategory category = gameCommandManager.getCategoryForPlugin(plugin);
        joinGame(player, category);
    }

    @Override
    public void leaveGame(Player player, Plugin plugin) {
        GameCmdCategory category = gameCommandManager.getCategoryForPlugin(plugin);
        leaveGame(player, category);
    }

    @Override
    public void joinGame(Player player, GameCmdCategory category) {
        gameCommandManager.setPluginForPlayer(player, category);
    }

    @Override
    public void leaveGame(Player player, GameCmdCategory category) {
        gameCommandManager.removePluginForPlayer(player, category);
    }

    @Override
    public void registerPluginAlias(Plugin plugin, String alias) {
        GameCmdCategory category = gameCommandManager.getCategoryForPlugin(plugin);
        gameCommandManager.registerPluginAlias(category, alias);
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
        GameCmdCategory category = gameCommandManager.getCategoryForPlugin(plugin);
        registerCommand(category, command, executor);
    }

    @Override
    public void registerCommand(Plugin plugin, GameService.CommandType command, TabExecutor executor, Permission permission) {
        GameCmdCategory category = gameCommandManager.getCategoryForPlugin(plugin);
        registerCommand(category, command, executor, permission);
    }

    @Override
    public void registerCommand(Plugin plugin, CommandType command, TabExecutor executor, String permission) {
        GameCmdCategory category = gameCommandManager.getCategoryForPlugin(plugin);
        registerCommand(category, command, executor, permission);
    }

    @Override
    public GameCmdCategory registerCommandCategory(String name, Plugin plugin) {
        return gameCommandManager.registerCommandCategory(name, plugin);
    }

    @Override
    public GameCmdCategory registerCommandCategory(Plugin plugin) {
        return registerCommandCategory(plugin.getName(), plugin);
    }

    @Override
    public void registerCommand(GameCmdCategory category, CommandType command, TabExecutor executor) {
        gameCommandManager.registerCommand(category, command, executor, null);
    }

    @Override
    public void registerCommand(GameCmdCategory category, CommandType command, TabExecutor executor, Permission permission) {
        gameCommandManager.registerCommand(category, command, executor, permission);
    }

    @Override
    public void registerCommand(GameCmdCategory category, CommandType command, TabExecutor executor, String permission) {
        Permission perm = Bukkit.getPluginManager().getPermission(permission);
        gameCommandManager.registerCommand(category, command, executor, perm);
    }

    @Override
    public boolean isPlayingAnyGame(Player player) {
        return gameCommandManager.isPlayingAnyGame(player);
    }

    @Override
    public void leaveCurrentGame(Player player) {
        gameCommandManager.leaveCurrentGame(player);
    }
}
