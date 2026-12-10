package com.wolfdrache.helper;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class WorldHelper {

    private static final Map<String, Object> worldLoadingTasks = new HashMap<>();

    public record WorldLoaderData(World world, boolean wasLoaded, boolean usesNamespace) {
    }

    public static @Nullable WorldLoaderData getOrLoadWorld(String worldName, @Nullable Plugin plugin) {
        if (worldName == null || worldName.isEmpty()) {
            return null;
        }
        synchronized (worldLoadingTasks.computeIfAbsent(worldName, _ -> new Object())) {
            World world = null;

            boolean usesNamespace = false;
            NamespacedKey worldKey = null;
            if (plugin != null) {
                worldKey = new NamespacedKey(
                        plugin,
                        worldName
                );
                world = Bukkit.getServer().getWorld(worldKey);
                usesNamespace = true;
            }
            if (world == null) {
                world = Bukkit.getServer().getWorld(worldName);
                usesNamespace = false;
            }

            if (world != null) {
                return new WorldLoaderData(world, true, usesNamespace);
            }

            File worldFolder = new File(Bukkit.getServer().getLevelDirectory().toFile(), "dimensions/minecraft/" + worldName);
            Plugin party = Bukkit.getServer().getPluginManager().getPlugin("Party");
            assert party != null;
            party.getLogger().info(
                    "Legacy: " + worldFolder.getAbsolutePath()
            );
            if (worldFolder.exists()) {
                world = Bukkit.getServer().createWorld(new WorldCreator(worldName));
                usesNamespace = false;
            } else if (worldKey != null && plugin != null) {
                File namespacedFolder = new File(Bukkit.getServer().getLevelDirectory().toFile(), "dimensions" + File.separator + worldKey.getNamespace() + File.separator + worldKey.getKey());
                party.getLogger().info(
                        "Namespaced: " + namespacedFolder.getAbsolutePath()
                );
                if (namespacedFolder.exists()) {
                    world = Bukkit.getServer().createWorld(new WorldCreator(worldKey));
                    usesNamespace = true;
                }
            }

            if (world != null) {
                return new WorldLoaderData(world, false, usesNamespace);
            }

            return null;
        }
    }
}
