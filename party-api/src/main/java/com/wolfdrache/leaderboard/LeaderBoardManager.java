package com.wolfdrache.leaderboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

import com.wolfdrache.helper.Helper;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;

public class LeaderBoardManager {
    private final Function<OfflinePlayer, IPlayerStats> playerStatsProvider;

    private final List<UUID> leaderboard = new ArrayList<>();

    private final Map<Integer, ArmorstandLB> armorstandMap = new HashMap<>();
    private final Plugin plugin;

    public LeaderBoardManager(Plugin plugin, Function<OfflinePlayer, IPlayerStats> playerStatsProvider, List<UUID> startLeaderboard) {
        this.plugin = plugin;
        this.playerStatsProvider = playerStatsProvider;
        LeaderBoardFileManager leaderBoardFileManager = new LeaderBoardFileManager(plugin);
        this.leaderboard.addAll(startLeaderboard);
        sortLeaderboard();
        this.armorstandMap.putAll(leaderBoardFileManager.loadArmorstandLB());
        removeOldArmorstands(plugin);
        updateArmorstands(plugin);
    }
    public LeaderBoardManager(Plugin plugin, Function<OfflinePlayer, IPlayerStats> playerStatsProvider) {
        List<UUID> startLeaderboard = new ArrayList<>();
        for (OfflinePlayer player : Bukkit.getOfflinePlayers()) {
            startLeaderboard.add(player.getUniqueId());
        }
        this(plugin, playerStatsProvider, startLeaderboard);
    }

    public void removeOldArmorstands(Plugin plugin) {
        for (ArmorstandLB armLB : armorstandMap.values()) {
            if (armLB == null || armLB.location == null || armLB.location.getWorld() == null) continue;
            Chunk armorstandChunk = armLB.location.getChunk();
            armorstandChunk.load();
            for (ArmorStand armorStand : armLB.location.getWorld().getEntitiesByClass(ArmorStand.class)) {
                if (ArmorstandLB.isLeaderboardArmorstand(armorStand, plugin)) {
                    armorStand.remove();
                }
            }
            for (TextDisplay textDisplay : armLB.location.getWorld().getEntitiesByClass(TextDisplay.class)) {
                if (ArmorstandLB.isLeaderboardArmorstand(textDisplay, plugin)) {
                    textDisplay.remove();
                }
            }
        }
    }

    public void onPlayerLoaded(Player player) {
        if (!leaderboard.contains(player.getUniqueId())) {
            leaderboard.add(player.getUniqueId());
            updateLeaderboard();
        }
    }

    private void sortLeaderboard() {
        leaderboard.sort((uuid1, uuid2) -> {
            IPlayerStats stats1 = playerStatsProvider.apply(Bukkit.getOfflinePlayer(uuid1));
            IPlayerStats stats2 = playerStatsProvider.apply(Bukkit.getOfflinePlayer(uuid2));
            return Integer.compare(stats2.getPoints(), stats1.getPoints());
        });
    }

    public void updateLeaderboard() {
        sortLeaderboard();
        updateArmorstands(plugin);
    }

    public int getRank(OfflinePlayer player) {
        return leaderboard.indexOf(player.getUniqueId()) + 1;
    }

    public int getPointsOfRank(int rank) {
        if (leaderboard.size() < rank) return 0;
        OfflinePlayer player = Bukkit.getOfflinePlayer(leaderboard.get(rank - 1));
        return playerStatsProvider.apply(player).getPoints();
    }

    public OfflinePlayer getPlayerAtRank(int rank) {
        if (leaderboard.size() < rank) return null;
        return Bukkit.getOfflinePlayer(leaderboard.get(rank - 1));
    }

    public int getLowestLeaderboardRank() {
        if (armorstandMap.isEmpty()) return 1;
        return armorstandMap.keySet().stream().max(Integer::compareTo).orElse(1);
    }

    private void updateArmorstands(Plugin plugin) {
        for (Map.Entry<Integer, ArmorstandLB> entry : armorstandMap.entrySet()) {
            updateArmorstand(entry.getValue(), entry.getKey(), plugin);
        }
    }

    private void updateArmorstand(ArmorstandLB armorstandLB, int rank, Plugin plugin) {
        if (leaderboard.size() < rank) return;
        if (armorstandLB == null || armorstandLB.location == null || armorstandLB.location.getWorld() == null) return;
        Chunk chunk = armorstandLB.location.getChunk();
        if (!chunk.isLoaded()) chunk.load();

        bindTrackedArmorstandsForRank(armorstandLB, plugin, rank);
        boolean hasMainStand = armorstandLB.armorStand != null && armorstandLB.armorStand.isValid() && !armorstandLB.armorStand.isDead();
        boolean hasStatisticStand = armorstandLB.statisticDisplay != null && armorstandLB.statisticDisplay.isValid() && !armorstandLB.statisticDisplay.isDead();
        if (!hasMainStand || !hasStatisticStand) {
            removeTaggedArmorstandsForRank(armorstandLB, plugin, rank);
            armorstandLB.summon(plugin, rank);
            bindTrackedArmorstandsForRank(armorstandLB, plugin, rank);
            hasMainStand = armorstandLB.armorStand != null && armorstandLB.armorStand.isValid() && !armorstandLB.armorStand.isDead();
            hasStatisticStand = armorstandLB.statisticDisplay != null && armorstandLB.statisticDisplay.isValid() && !armorstandLB.statisticDisplay.isDead();
        }
        if (!hasMainStand || !hasStatisticStand) return;

        OfflinePlayer topPlayer = Bukkit.getOfflinePlayer(leaderboard.get(rank - 1));
        ItemStack playerHead = createPlayerHead(topPlayer);
        int points = playerStatsProvider.apply(topPlayer).getPoints();
        armorstandLB.armorStand.customName(Helper.createComponent("§6" + rank + ". " + topPlayer.getName() + " §7- §e" + Helper.formatNumber(points)));
        EntityEquipment equipment = armorstandLB.armorStand.getEquipment();
        equipment.setHelmet(playerHead);
        String pointsStatistics = playerStatsProvider.apply(topPlayer).getPointsStatistics();
        armorstandLB.statisticDisplay.customName(Helper.createComponent("§e" + pointsStatistics));
    }

    private void bindTrackedArmorstandsForRank(ArmorstandLB armorstandLB, Plugin plugin, int rank) {
        if (armorstandLB == null || armorstandLB.location == null || armorstandLB.location.getWorld() == null) return;
        Location baseLocation = armorstandLB.location;
        Location statisticLocation = baseLocation.clone().add(0, armorstandLB.small ? 1.25 : 2.25, 0);
        ArmorStand mainStand = null;
        TextDisplay statsStand = null;
        for (ArmorStand armorStand : baseLocation.getWorld().getEntitiesByClass(ArmorStand.class)) {
            if (!ArmorstandLB.isLeaderboardArmorstandForRank(armorStand, plugin, rank)) continue;
            Location armorStandLocation = armorStand.getLocation();
            if (armorStandLocation.distanceSquared(baseLocation) <= 0.25) {
                mainStand = armorStand;
            }
        }
        for (TextDisplay textDisplay : baseLocation.getWorld().getEntitiesByClass(TextDisplay.class)) {
            if (!ArmorstandLB.isLeaderboardArmorstandForRank(textDisplay, plugin, rank)) continue;
            Location textDisplayLocation = textDisplay.getLocation();
            if (textDisplayLocation.distanceSquared(statisticLocation) <= 0.25) {
                statsStand = textDisplay;
            }
        }
        armorstandLB.armorStand = mainStand;
        armorstandLB.statisticDisplay = statsStand;
    }

    private void removeTaggedArmorstandsForRank(ArmorstandLB armorstandLB, Plugin plugin, int rank) {
        if (armorstandLB == null || armorstandLB.location == null || armorstandLB.location.getWorld() == null) return;
        for (ArmorStand armorStand : armorstandLB.location.getWorld().getEntitiesByClass(ArmorStand.class)) {
            if (ArmorstandLB.isLeaderboardArmorstandForRank(armorStand, plugin, rank)) {
                armorStand.remove();
            }
        }
    }

    private ItemStack createPlayerHead(OfflinePlayer player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(player);
            head.setItemMeta(meta);
        }
        return head;
    }
}
