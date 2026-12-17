# AchievementService - Developer Quick Guide

This guide shows how to create and update custom achievements with `AchievementService`.

## 1) Get the service

```java
AchievementService achievementService = ApiService.getAchievementService();
```

## 2) Define achievement types

Each achievement tracks one or more `IAchievementType` values.

- `getName()` is the storage key (must be stable).
- `getSyncFunction()` is optional:
  - return `null` for normal incremental progress,
  - return a function for synced progress (computed from external data).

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

`maxProgress` defines required values per type.

```java
Achievement slayer = new Achievement(
    1,
    "Mob Slayer",
    "Kill 100 mobs",
    Material.IRON_SWORD,
    Map.of(CombatType.MOB_KILLS, () -> 100),
    250
);

achievementService.registerAchievement(slayer, combatCategory);
```
the Achievements are stored in order of the registration. The registerAchievement method returns a boolean indicating whether the registration was successful or if the given id already exists.

## 5) Update progress when gameplay events happen

```java
achievementService.updateAchievementTypeProgress(player, combatCategory, CombatType.MOB_KILLS, 1);
```

## What the system does automatically

- Checks whether affected achievements are now complete.
- Marks completed achievements for the player.
- Awards the configured coin reward.
- Persists progress for the category.

## Useful read APIs

- `getAchievements(category)` - list achievements in a category.
- `getCategories()` - list all categories.
- `getAmountDone(player, category)` - completed count for one category.
- `getAchievementType(category, typeName)` - resolve a type by stored name.

## Notes / best practices

- Keep achievement IDs unique **inside each category**.
- Reuse stable type instances (for example `enum` constants) to avoid key mismatches.
- Use synced types (`getSyncFunction()`) for values that should reflect external systems/statistics.
