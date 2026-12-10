package com.wolfdrache.serverapi.gamemodes;

import java.util.List;
import java.util.function.Function;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.Permission;
import org.bukkit.plugin.Plugin;

public interface GameService {
    public enum CommandType {
        JOIN (true),
        LEAVE (false),
        START (false),
        ADMIN (true),
        STATS (true),
        FORCEJOIN (true),
        LEADERBOARD (true);

        public final boolean requiresPlugin;
        CommandType(boolean requiresPlugin) {
            this.requiresPlugin = requiresPlugin;
        }
    }

    @Deprecated (forRemoval = true)
    void registerCommand(Plugin plugin, GameCommandTypes command, TabExecutor executor);

    @Deprecated
    void registerCommand(Plugin plugin, CommandType command, TabExecutor executor);
    @Deprecated
    void registerCommand(Plugin plugin, CommandType command, TabExecutor executor, Permission permission);
    @Deprecated
    void registerCommand(Plugin plugin, CommandType command, TabExecutor executor, String permission);

    GameCmdCategory registerCommandCategory(String name, Plugin plugin);
    GameCmdCategory registerCommandCategory(Plugin plugin);
    void registerCommand(GameCmdCategory category, CommandType command, TabExecutor executor);
    void registerCommand(GameCmdCategory category, CommandType command, TabExecutor executor, Permission permission);
    void registerCommand(GameCmdCategory category, CommandType command, TabExecutor executor, String permission);

    @Deprecated (forRemoval = true)
    void joinPlugin(Player player, Plugin plugin);
    @Deprecated (forRemoval = true)
    void leaveGame(Player player, Plugin plugin);

    @Deprecated
    void joinGame(Player player, GameCmdCategory category);
    @Deprecated
    void leaveGame(Player player, GameCmdCategory category);

    @Deprecated (forRemoval = true)
    void registerPluginAlias(Plugin plugin, String alias);
    void registerStatsDisplayItem(Function<OfflinePlayer, ItemStack> itemSupplier);
    List<ItemStack> getStatsItems(OfflinePlayer player);
    boolean isPlayingAnyGame(Player player);
    void leaveCurrentGame(Player player);
}
