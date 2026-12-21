package com.wolfdrache.party.achievements;

import java.util.*;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.party.Party;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import com.wolfdrache.party.general.CoinManager;
import com.wolfdrache.party.general.FileManager;
import com.wolfdrache.party.general.MessageHelper;
import com.wolfdrache.serverapi.achievements.AchievementCategory;
import com.wolfdrache.serverapi.achievements.AchievementProgress;
import com.wolfdrache.serverapi.achievements.Achievement.IAchievementType;
import com.wolfdrache.serverapi.achievements.Achievement;
import org.bukkit.scheduler.BukkitTask;

public class AchievementManager {
    private final FileManager fileManager;
    private final CoinManager coinManager;
    
    private final Map<AchievementCategory, Map<IAchievementType, List<Achievement>>> achievements = new HashMap<>();
    private final Set<AchievementCategory> categorysToUpdate = new HashSet<>();
    private final BukkitTask updateTask;

    public AchievementManager(FileManager fileManager, CoinManager coinManager) {
        this.fileManager = fileManager;
        this.coinManager = coinManager;
        this.updateTask = Bukkit.getScheduler().runTaskTimer(Party.getInstance(), () -> {
            for (AchievementCategory category : categorysToUpdate) {
                saveAchievementProgress(category);
            }
            categorysToUpdate.clear();
        }, 0L, 1200L); // 1200 ticks = 1 minute
    }

    public void stopCategoryUpdateTask() {
        if (updateTask != null) {
            updateTask.cancel();
        }
    }

    public boolean registerAchievement(AchievementCategory category, Achievement achievement) {
        if (category.hasAchievement(achievement.getId())) return false;
        Map<IAchievementType, List<Achievement>> categoryMap = achievements.computeIfAbsent(category, _ -> new HashMap<>());
        for (IAchievementType type : achievement.getTypes()) {
            List<Achievement> typeList = categoryMap.computeIfAbsent(type, _ -> new ArrayList<>());
            typeList.add(achievement);
        }
        category.addAchievement(achievement);
        if (checkPlayerUnlocks(category, achievement)) {
            fileManager.saveAchievementProgress(category);
        }
        return true;
    }

    private boolean checkPlayerUnlocks(AchievementCategory category, Achievement achievement) {
        Map<OfflinePlayer, AchievementProgress> progressMap = category.getProgress();
        boolean anyUnlocked = false;
        for (Map.Entry<OfflinePlayer, AchievementProgress> entry : progressMap.entrySet()) {
            OfflinePlayer player = entry.getKey();
            if (category.isCompleted(player, achievement)) continue;
            AchievementProgress playerProgress = entry.getValue();
            boolean completed = true;
            for (IAchievementType type : achievement.getTypes()) {
                if (playerProgress.getProgress(type) < achievement.getMaxProgress(type)) {
                    completed = false;
                    break;
                }
            }
            if (completed) {
                unlockAchievement(player, achievement, category);
                anyUnlocked = true;
            }
        }
        return anyUnlocked;
    }

    public void updateAchievementProgress(OfflinePlayer player, AchievementCategory category, IAchievementType type, int progress) {
        AchievementProgress playerProgress = category.getProgress(player);
        category.setProgress(player, playerProgress);
        int newProgress;
        if (type.getSyncFunction() != null) {
            newProgress = type.getSyncFunction().apply(player);
        } else {
            newProgress = playerProgress.getProgress(type) + progress;
        }
        playerProgress.setProgress(type, newProgress);
        for (Achievement achievement : achievements.get(category).getOrDefault(type, new ArrayList<>())) {
            if (category.isCompleted(player, achievement)) continue;
            boolean completed = true;
            for (IAchievementType acType : achievement.getTypes()) {
                if (playerProgress.getProgress(acType) < achievement.getMaxProgress(acType)) {
                    completed = false;
                    break;
                }
            }
            if (completed) {
                unlockAchievement(player, achievement, category);
            }
            categorysToUpdate.add(category);
        }
    }

    public void saveAchievementProgress(AchievementCategory category) {
        fileManager.saveAchievementProgress(category);
    }

    public void registerCategory(AchievementCategory category) {
        achievements.putIfAbsent(category, new HashMap<>());
        category.setProgress(fileManager.getAchievementProgress(category));
    }

    public void unlockAchievement(OfflinePlayer player, Achievement achievement, AchievementCategory category) {
            category.completeAchievement(player, achievement);
            coinManager.depositCoins(player, achievement.getReward());
            if (player instanceof Player onlinePlayer) {
                MessageHelper.sendMessage(onlinePlayer, MessageHelper.Type.ACHIEVEMENT, "§7Du hast das Achievement§8: §e" + achievement.getName() + " §7freigeschaltet!");
                MessageHelper.sendMessage(onlinePlayer, MessageHelper.Type.ACHIEVEMENT, "§7Du erhältst §6" + Helper.formatNumber(achievement.getReward()) + " §7Coins!");
            }
    }

    public List<Achievement> getAchievements(AchievementCategory category) {
        return category.getAchievements();
    }

    public List<AchievementCategory> getCategories() {
        return new ArrayList<>(achievements.keySet());
    }

    public int getAmountDone(OfflinePlayer player, AchievementCategory category) {
        int amountDone = 0;
        List<Achievement> achievementList = getAchievements(category);
        for (Achievement achievement : achievementList) {
            if (category.isCompleted(player, achievement)) {
                amountDone++;
            }
        }
        return amountDone;
    }
}
