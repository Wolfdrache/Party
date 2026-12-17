package com.wolfdrache.party.gamemodes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.wolfdrache.serverapi.gamemodes.GameCmdCategory;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.Plugin;

import com.wolfdrache.serverapi.gamemodes.GameService.CommandType;
import org.jetbrains.annotations.Nullable;

public class GameCommandManager {
    private record CommandData(TabExecutor executor, Permission permission, Plugin plugin, CommandType commandType) {
    }
    private final Map<CommandType, Map<GameCmdCategory, CommandData>> commands = new HashMap<>();
    private final Map<Player, GameCmdCategory> playerPluginMap = new HashMap<>();
    private final Map<GameCmdCategory, String> pluginAliases = new HashMap<>();
    private final List<Function<OfflinePlayer, ItemStack>> statsDisplayItems = new ArrayList<>();
    private final Map<Plugin, GameCmdCategory> latestPluginCategoryMap = new HashMap<>();
    private final List<GameCmdCategory> registeredCategories = new ArrayList<>();

    public void registerCommand(GameCmdCategory category, CommandType command, TabExecutor executor, @Nullable Permission permission) {
        commands.computeIfAbsent(command, _ -> new HashMap<>()).put(category, new CommandData(executor, permission, category.plugin, command));
    }

    public GameCmdCategory registerCommandCategory(String name, Plugin plugin) {
        for (GameCmdCategory category : registeredCategories) {
            if (category.name.equalsIgnoreCase(name)) {
                return category;
            }
        }
        GameCmdCategory category = new GameCmdCategory(name, plugin);
        registeredCategories.add(category);
        latestPluginCategoryMap.put(plugin, category);
        return category;
    }

    public @Nullable GameCmdCategory getCategoryForPlugin(Plugin plugin) {
        if (latestPluginCategoryMap.containsKey(plugin)) {
            return latestPluginCategoryMap.get(plugin);
        }
        GameCmdCategory category = registerCommandCategory(plugin.getName(), plugin);
        latestPluginCategoryMap.put(plugin, category);
        return category;
    }

    public List<String> getRegisteredPluginsForCommand(CommandType command, Player player) {
        Map<GameCmdCategory, CommandData> pluginMap = commands.get(command);
        if (pluginMap == null) {
            return new ArrayList<>();
        }
        List<String> pluginNames = new ArrayList<>();
        for (GameCmdCategory category : pluginMap.keySet()) {
            CommandData commandData = pluginMap.get(category);
            if (commandData.permission != null && !player.hasPermission(commandData.permission)) {
                continue;
            }
            if (pluginAliases.containsKey(category)) {
                pluginNames.add(pluginAliases.get(category));
            } else {
                pluginNames.add(category.name);
            }
        }
        return pluginNames;
    }

    public GameCmdCategory getPluginForCommand(CommandType command, String pluginName) {
        Map<GameCmdCategory, CommandData> pluginMap = commands.get(command);
        if (pluginMap == null) {
            return null;
        }
        for (GameCmdCategory category : pluginMap.keySet()) {
            String pluginAlias = pluginAliases.get(category);
            if (pluginAlias == null) pluginAlias = category.name;
            if (pluginAlias.equalsIgnoreCase(pluginName)) {
                return category;
            }
        }
        return null;
    }

    public TabExecutor getExecutorForCommand(CommandType command, GameCmdCategory category, Player player) {
        Map<GameCmdCategory, CommandData> pluginMap = commands.get(command);
        if (pluginMap == null) {
            return null;
        }
        CommandData commandData = pluginMap.get(category);
        if (commandData == null) {
            return null;
        }
        if (commandData.permission != null && !player.hasPermission(commandData.permission)) {
            return null;
        }
        return commandData.executor;
    }

    public GameCmdCategory getPluginForPlayer(Player player) {
        return playerPluginMap.get(player);
    }

    public void setPluginForPlayer(Player player, GameCmdCategory category) {
        playerPluginMap.put(player, category);
    }

    public void removePluginForPlayer(Player player) {
        playerPluginMap.remove(player);
    }

    public void removePluginForPlayer(Player player, GameCmdCategory category) {
        if (playerPluginMap.get(player) == category) {
            playerPluginMap.remove(player);
        }
    }

    public void registerPluginAlias(GameCmdCategory category, String alias) {
        pluginAliases.put(category, alias);
    }

    public void registerStatsDisplayItem(Function<OfflinePlayer, ItemStack> itemSupplier) {
        statsDisplayItems.add(itemSupplier);
    }

    public List<ItemStack> getStatsItems(OfflinePlayer player) {
        List<ItemStack> items = new ArrayList<>();
        for (Function<OfflinePlayer, ItemStack> itemSupplier : statsDisplayItems) {
            items.add(itemSupplier.apply(player));
        }
        return items;
    }

    public boolean isPlayingAnyGame(Player player) {
        return playerPluginMap.containsKey(player);
    }

    public void leaveCurrentGame(Player player) {
        GameCmdCategory category = playerPluginMap.get(player);
        TabExecutor executor = getExecutorForCommand(CommandType.LEAVE, category, player);
        if (executor != null) {
            executor.onCommand(player, null, "leave", new String[0]);
        }
        playerPluginMap.remove(player);
    }
}
