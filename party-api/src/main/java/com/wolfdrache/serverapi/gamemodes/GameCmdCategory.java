package com.wolfdrache.serverapi.gamemodes;

import org.bukkit.plugin.Plugin;

public class GameCmdCategory {
    public final String name;
    public final Plugin plugin;

    public GameCmdCategory(String name, Plugin plugin) {
        this.name = name;
        this.plugin = plugin;
    }
}
