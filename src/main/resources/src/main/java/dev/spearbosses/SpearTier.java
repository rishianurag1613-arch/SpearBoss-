package dev.spearbosses;

import org.bukkit.Material;

public enum SpearTier {
    WOOD("Wooden", Material.WOODEN_SPEAR, "Quick Dash", "Splinter Throw", 60.0),
    STONE("Stone", Material.STONE_SPEAR, "Earth Spike", "Stone Skin", 100.0),
    COPPER("Copper", Material.COPPER_SPEAR, "Chain Lightning", "Static Charge", 140.0),
    IRON("Iron", Material.IRON_SPEAR, "Blade Storm", "Iron Wall", 200.0),
    GOLD("Golden", Material.GOLDEN_SPEAR, "Midas Touch", "Greed Pull", 260.0),
    DIAMOND("Diamond", Material.DIAMOND_SPEAR, "Crystal Pierce", "Prism Shield", 340.0),
    NETHERITE("Netherite", Material.NETHERITE_SPEAR, "Inferno Slam", "Wither Lunge", 500.0);

    public final String display;
    public final Material material;
    public final String ability1;
    public final String ability2;
    public final double bossHealth;

    SpearTier(String display, Material material, String a1, String a2, double bossHealth) {
        this.display = display;
        this.material = material;
        this.ability1 = a1;
        this.ability2 = a2;
        this.bossHealth = bossHealth;
    }
}
