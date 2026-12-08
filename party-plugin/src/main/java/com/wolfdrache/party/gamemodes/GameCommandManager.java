package com.wolfdrache.party.gamemodes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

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
    private final Map<CommandType, Map<Plugin, CommandData>> commands = new HashMap<>();
    private final Map<Player, Plugin> playerPluginMap = new HashMap<>();
    private final Map<Plugin, String> pluginAliases = new HashMap<>();
    private final List<Function<OfflinePlayer, ItemStack>> statsDisplayItems = new ArrayList<>();

    public void registerCommand(Plugin plugin, CommandType command, TabExecutor executor, @Nullable Permission permission) {
        commands.computeIfAbsent(command, _ -> new HashMap<>()).put(plugin, new CommandData(executor, permission, plugin, command));
    }

    public List<String> getRegisteredPluginsForCommand(CommandType command, Player player) {
        Map<Plugin, CommandData> pluginMap = commands.get(command);
        if (pluginMap == null) {
            return new ArrayList<>();
        }
        List<String> pluginNames = new ArrayList<>();
        for (Plugin plugin : pluginMap.keySet()) {
            CommandData commandData = pluginMap.get(plugin);
            if (commandData.permission != null && !player.hasPermission(commandData.permission)) {
                continue;
            }
            if (pluginAliases.containsKey(plugin)) {
                pluginNames.add(pluginAliases.get(plugin));
            } else {
                pluginNames.add(plugin.getName());
            }
        }
        return pluginNames;
    }

    public Plugin getPluginForCommand(CommandType command, String pluginName) {
        Map<Plugin, CommandData> pluginMap = commands.get(command);
        if (pluginMap == null) {
            return null;
        }
        for (Plugin plugin : pluginMap.keySet()) {
            String pluginAlias = pluginAliases.get(plugin);
            if (pluginAlias == null) pluginAlias = plugin.getName();
            if (pluginAlias.equalsIgnoreCase(pluginName)) {
                return plugin;
            }
        }
        return null;
    }

    public TabExecutor getExecutorForCommand(CommandType command, Plugin plugin, Player player) {
        Map<Plugin, CommandData> pluginMap = commands.get(command);
        if (pluginMap == null) {
            return null;
        }
        CommandData commandData = pluginMap.get(plugin);
        if (commandData == null) {
            return null;
        }
        if (commandData.permission != null && !player.hasPermission(commandData.permission)) {
            return null;
        }
        return commandData.executor;
    }

    public Plugin getPluginForPlayer(Player player) {
        return playerPluginMap.get(player);
    }

    public void setPluginForPlayer(Player player, Plugin plugin) {
        playerPluginMap.put(player, plugin);
    }

    public void removePluginForPlayer(Player player) {
        playerPluginMap.remove(player);
    }

    public void removePluginForPlayer(Player player, Plugin plugin) {
        if (playerPluginMap.get(player) == plugin) {
            playerPluginMap.remove(player);
        }
    }

    public void registerPluginAlias(Plugin plugin, String alias) {
        pluginAliases.put(plugin, alias);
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
        Plugin plugin = playerPluginMap.get(player);
        TabExecutor executor = getExecutorForCommand(CommandType.LEAVE, plugin, player);
        if (executor != null) {
            executor.onCommand(player, null, "leave", new String[0]);
        }
        playerPluginMap.remove(player);
    }

    public String getPluginAlias(Plugin plugin) {
        String alias = pluginAliases.get(plugin);
        if (alias == null) {
            return plugin.getName();
        }
        return alias;
    }
}
