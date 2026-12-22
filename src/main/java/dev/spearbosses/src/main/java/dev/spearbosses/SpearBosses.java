package dev.spearbosses;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public class SpearBosses extends JavaPlugin {
    private static SpearBosses instance;
    public static NamespacedKey SPEAR_KEY;
    public static NamespacedKey SUMMON_KEY;
    public static NamespacedKey BOSS_KEY;
    private BossManager bossManager;

    @Override
    public void onEnable() {
        instance = this;
        SPEAR_KEY = new NamespacedKey(this, "spear_tier");
        SUMMON_KEY = new NamespacedKey(this, "summon_tier");
        BOSS_KEY = new NamespacedKey(this, "boss_tier");
        bossManager = new BossManager(this);
        getServer().getPluginManager().registerEvents(bossManager, this);
        getServer().getPluginManager().registerEvents(new AbilityListener(this), this);
        getCommand("spearboss").setExecutor(new AdminCommand());
        SummonRecipes.register(this);
    }

    public static SpearBosses get() {
        return instance;
    }
}
