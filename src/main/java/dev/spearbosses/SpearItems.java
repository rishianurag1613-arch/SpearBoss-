package dev.spearbosses;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class SpearItems {

    public static ItemStack createSpear(SpearTier tier) {
        ItemStack item = new ItemStack(tier.material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(tier.display + " Spear of the Boss", NamedTextColor.GOLD)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Right click: " + tier.ability1, NamedTextColor.AQUA)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("Sneak + right click: " + tier.ability2, NamedTextColor.LIGHT_PURPLE)
                        .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(SpearBosses.SPEAR_KEY, PersistentDataType.STRING, tier.name());
        item.setItemMeta(meta);
        return item;
    }

    public static SpearTier getSpearTier(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String s = item.getItemMeta().getPersistentDataContainer()
                .get(SpearBosses.SPEAR_KEY, PersistentDataType.STRING);
        return s == null ? null : SpearTier.valueOf(s);
    }

    public static ItemStack createSummonItem(SpearTier tier) {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(tier.display + " Boss Summon", NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(Component.text("Right click on the ground to summon the boss", NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false)));
        meta.getPersistentDataContainer().set(SpearBosses.SUMMON_KEY, PersistentDataType.STRING, tier.name());
        item.setItemMeta(meta);
        return item;
    }

    public static SpearTier getSummonTier(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String s = item.getItemMeta().getPersistentDataContainer()
                .get(SpearBosses.SUMMON_KEY, PersistentDataType.STRING);
        return s == null ? null : SpearTier.valueOf(s);
    }
}
