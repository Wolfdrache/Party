# AchievementService - Developer Quick Guide

This guide shows how to create and update custom achievements with `AchievementService`.

## 1) Get the service

```java
AchievementService achievementService = ApiService.getAchievementService();
```

## 2) Define achievement types

Each achievement tracks one or more `IAchievementType` values.

- `getName()` is the storage key and should stay stable.
- `getSyncFunction()` is optional:
  - return `null` for normal incremental progress,
  - return a function for synced progress computed from external data.

```java
public enum CombatType implements Achievement.IAchievementType {
    MOB_KILLS;

    @Override
    public String getName() {
        return "mob_kills";
    }

    @Override
    public Function<OfflinePlayer, Integer> getSyncFunction() {
        return null; // increment via updateAchievementTypeProgress(...)
    }
}
```

## 3) Register a category

```java
AchievementCategory combatCategory = achievementService.registerAchievementCategory(
    "combat",
    Material.DIAMOND_SWORD,
    "§7Combat",
    Set.of(CombatType.MOB_KILLS)
);
```

## 4) Register achievements in that category

`maxProgress` defines the required value per type.

```java
Achievement slayer = new Achievement(
    1,
    "Mob Slayer",
    "Kill 100 mobs",
    Material.IRON_SWORD,
    Map.of(CombatType.MOB_KILLS, () -> 100),
    250
);

boolean registered = achievementService.registerAchievement(slayer, combatCategory);
```

Achievements are stored in registration order. `registerAchievement(...)` returns `false` if the achievement ID already exists in that category.

## 5) Update progress when gameplay events happen

Use the overload that matches your player object:

```java
achievementService.updateAchievementTypeProgress(player, combatCategory, CombatType.MOB_KILLS, 1);
```

```java
achievementService.updateAchievementTypeProgress(offlinePlayer, combatCategory, CombatType.MOB_KILLS, 1);
```

## What the system does automatically

- Checks whether affected achievements are complete.
- Marks completed achievements for the player.
- Awards the configured coin reward.

## Useful APIs

- `getAchievements(category)` - list achievements in a category.
- `getCategories()` - list all categories.
- `getAmountDone(player, category)` - completed count for one category.
- `getAmountDone(offlinePlayer, category)` - completed count for one category.
- `getAchievementType(category, typeName)` - resolve a type by stored name.
- `saveAchievementProgress(category)` - persist progress for one category.

## Notes and best practices

- Keep achievement IDs unique **inside each category**.
- Reuse stable type instances (for example enum constants) to avoid key mismatches.
- Use synced types (`getSyncFunction()`) when progress should reflect external systems or statistics.
