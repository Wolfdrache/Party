package com.wolfdrache.helper;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.model.group.Group;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

public class Helper {

    private static final NumberFormat format = NumberFormat.getInstance(Locale.GERMANY);
    private static final LuckPerms luckPerms = LuckPermsProvider.get();

    private static User getUser(OfflinePlayer player) {
        return luckPerms.getUserManager().getUser(player.getUniqueId());
    }

    public static String getRankColor(OfflinePlayer player) {
        String color = getRankDisplayName(player);
        if (color == null || color.length() < 2) return "§7";
        return color.substring(0, 2);
    }

    public static String getRankPrefix(OfflinePlayer player) {
        User user = getUser(player);

        if (user == null) return "";

        String prefix = user.getCachedData()
                .getMetaData()
                .getPrefix();

        return prefix != null ? prefix.replace("&", "§") : "";
    }

    public static String getRankSuffix(OfflinePlayer player) {
        User user = getUser(player);

        if (user == null) return "";

        String suffix = user.getCachedData()
                .getMetaData()
                .getSuffix();

        return suffix != null ? suffix.replace("&", "§") : "";
    }

    public static String getRankDisplayName(OfflinePlayer player) {
        User user = getUser(player);

        if (user == null) return "";

        String playerGroup = user.getPrimaryGroup();

        Group group = luckPerms.getGroupManager().getGroup(playerGroup);

        if (group == null) return playerGroup;

        String rankName = group.getDisplayName();

        return rankName != null
                ? rankName.replace("&", "§")
                : playerGroup;
    }

    public static String getPlayerRankName(OfflinePlayer player) {
        String prefix = getRankPrefix(player);
        String suffix = getRankSuffix(player);

        String name = player.getName() != null
                ? player.getName()
                : "Unknown";

        return prefix + name + suffix;
    }

    public static String makeBold(String text) {
        if (text == null || text.isEmpty()) return "§l";

        StringBuilder builder = new StringBuilder("§l");

        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);

            if (current == '§' && i + 1 < text.length()) {
                char code = Character.toLowerCase(text.charAt(i + 1));

                // Keep RGB hex color sequences intact and re-apply bold once after the full sequence.
                if (code == 'x' && isHexColorSequence(text, i)) {
                    builder.append(text, i, i + 14);
                    builder.append("§l");
                    i += 13;
                    continue;
                }

                builder.append('§').append(text.charAt(i + 1));

                // Legacy color codes and reset remove formatting, so re-apply bold after them.
                if (isLegacyColor(code) || code == 'r') {
                    builder.append("§l");
                }

                i++;
                continue;
            }

            builder.append(current);
        }

        return builder.toString();
    }

    private static boolean isLegacyColor(char code) {
        return (code >= '0' && code <= '9') || (code >= 'a' && code <= 'f');
    }

    private static boolean isHexColorSequence(String text, int startIndex) {
        if (startIndex + 13 >= text.length()) return false;
        if (Character.toLowerCase(text.charAt(startIndex + 1)) != 'x') return false;

        for (int segment = 0; segment < 6; segment++) {
            int markerIndex = startIndex + 2 + (segment * 2);
            int valueIndex = markerIndex + 1;

            if (text.charAt(markerIndex) != '§') return false;
            if (Character.digit(text.charAt(valueIndex), 16) == -1) return false;
        }

        return true;
    }

    public static Component createComponent(String text) {
        return LegacyComponentSerializer.legacySection()
                .deserialize(text)
                .decoration(TextDecoration.ITALIC, false);
    }

    public static String formatNumber(int number) {
        return format.format(number);
    }

    public static ItemStack createPlayerHead(OfflinePlayer player) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setOwningPlayer(player);
            head.setItemMeta(meta);
        }
        return head;
    }
    public static ItemStack createTexturedHead(String texture) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) item.getItemMeta();

        PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID());
        profile.setProperty(new ProfileProperty("textures", texture));

        meta.setPlayerProfile(profile);
        item.setItemMeta(meta);
        return item;
    }

    public static ItemStack createNamedItem(Material material, String displayName) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(createComponent(displayName));
            item.setItemMeta(meta);
        }
        return item;
    }
    public static ItemStack createNamedItem(ItemStack item, String displayName) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(createComponent(displayName));
            item.setItemMeta(meta);
        }
        return item;
    }
    public static ItemStack createItemWithLore(Material material, String displayName, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(createComponent(displayName));
            meta.lore(Arrays.stream(lore)
                    .map(Helper::createComponent)
                    .toList());
            item.setItemMeta(meta);
        }
        return item;
    }
    public static ItemStack createItemWithLore(ItemStack item, String displayName, String... lore) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(createComponent(displayName));
            meta.lore(Arrays.stream(lore)
                    .map(Helper::createComponent)
                    .toList());
            item.setItemMeta(meta);
        }
        return item;
    }
    public static ItemStack hideAttributes(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            meta.addItemFlags(ItemFlag.HIDE_STORED_ENCHANTS);
            meta.addItemFlags(ItemFlag.HIDE_DESTROYS);
            meta.addItemFlags(ItemFlag.HIDE_PLACED_ON);
            meta.addItemFlags(ItemFlag.HIDE_DYE);
            meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
            meta.addItemFlags(ItemFlag.HIDE_ARMOR_TRIM);
            item.setItemMeta(meta);
        }
        return item;
    }
    public static ItemStack giveArmorTrim(ItemStack item, TrimPattern pattern, TrimMaterial material) {
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof ArmorMeta armorMeta) {
            armorMeta.setTrim(new ArmorTrim(material, pattern));
            item.setItemMeta(meta);
        }
        return item;
    }
}
