package dev.spearbosses;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

public class SummonRecipes {

    public static void register(JavaPlugin plugin) {
        add(plugin, SpearTier.WOOD, Material.OAK_PLANKS, Material.STICK);
        add(plugin, SpearTier.STONE, Material.COBBLESTONE, Material.STICK);
        add(plugin, SpearTier.COPPER, Material.COPPER_INGOT, Material.STICK);
        add(plugin, SpearTier.IRON, Material.IRON_INGOT, Material.STICK);
        add(plugin, SpearTier.GOLD, Material.GOLD_INGOT, Material.STICK);
        add(plugin, SpearTier.DIAMOND, Material.DIAMOND, Material.STICK);
        add(plugin, SpearTier.NETHERITE, Material.NETHERITE_INGOT, Material.STICK);
    }

    // Shape: 3 of the tier material on top, a stick in the middle, nether star base.
    private static void add(JavaPlugin plugin, SpearTier tier, Material main, Material mid) {
        NamespacedKey key = new NamespacedKey(plugin, "summon_" + tier.name().toLowerCase());
        ShapedRecipe recipe = new ShapedRecipe(key, SpearItems.createSummonItem(tier));
        recipe.shape("MMM", "MSM", "MMM");
        recipe.setIngredient('M', main);
        recipe.setIngredient('S', mid);
        plugin.getServer().addRecipe(recipe);
    }
}
