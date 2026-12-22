package dev.spearbosses;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.projectiles.ProjectileSource;

import java.util.*;

public class BossManager implements Listener {

    private final JavaPlugin plugin;
    // boss entity id -> (player id -> total damage)
    private final Map<UUID, Map<UUID, Double>> damageMap = new HashMap<>();

    public BossManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onSummon(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack hand = e.getItem();
        SpearTier tier = SpearItems.getSummonTier(hand);
        if (tier == null) return;
        e.setCancelled(true);

        Player p = e.getPlayer();
        hand.setAmount(hand.getAmount() - 1);
        Location loc = e.getClickedBlock().getLocation().add(0.5, 1, 0.5);
        spawnBoss(tier, loc);
        Bukkit.broadcast(Component.text(p.getName() + " summoned the " + tier.display + " Boss!", NamedTextColor.RED));
    }

    private void spawnBoss(SpearTier tier, Location loc) {
        EntityType type = switch (tier) {
            case WOOD -> EntityType.ZOMBIE;
            case STONE -> EntityType.HUSK;
            case COPPER -> EntityType.STRAY;
            case IRON -> EntityType.VINDICATOR;
            case GOLD -> EntityType.PIGLIN_BRUTE;
            case DIAMOND -> EntityType.WITHER_SKELETON;
            case NETHERITE -> EntityType.RAVAGER;
        };
        LivingEntity boss = (LivingEntity) loc.getWorld().spawnEntity(loc, type);
        boss.customName(Component.text(tier.display + " Boss", NamedTextColor.DARK_RED));
        boss.setCustomNameVisible(true);
        boss.setRemoveWhenFarAway(false);
        boss.getAttribute(Attribute.MAX_HEALTH).setBaseValue(tier.bossHealth);
        boss.setHealth(tier.bossHealth);
        boss.getPersistentDataContainer().set(SpearBosses.BOSS_KEY, PersistentDataType.STRING, tier.name());
        damageMap.put(boss.getUniqueId(), new HashMap<>());
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof LivingEntity boss)) return;
        Map<UUID, Double> dmg = damageMap.get(boss.getUniqueId());
        if (dmg == null) return;

        Player attacker = null;
        if (e.getDamager() instanceof Player p) {
            attacker = p;
        } else if (e.getDamager() instanceof Projectile proj) {
            ProjectileSource src = proj.getShooter();
            if (src instanceof Player p) attacker = p;
        }
        if (attacker == null) return;

        // cap at remaining health so overkill does not inflate the total
        double dealt = Math.min(e.getFinalDamage(), boss.getHealth());
        dmg.merge(attacker.getUniqueId(), dealt, Double::sum);
    }

    @EventHandler
    public void onBossDeath(EntityDeathEvent e) {
        LivingEntity boss = e.getEntity();
        Map<UUID, Double> dmg = damageMap.remove(boss.getUniqueId());
        if (dmg == null || dmg.isEmpty()) return;

        String tierName = boss.getPersistentDataContainer()
                .get(SpearBosses.BOSS_KEY, PersistentDataType.STRING);
        if (tierName == null) return;
        SpearTier tier = SpearTier.valueOf(tierName);

        // only the single top damage dealer wins
        UUID topId = Collections.max(dmg.entrySet(), Map.Entry.comparingByValue()).getKey();
        double topDamage = dmg.get(topId);
        Player winner = Bukkit.getPlayer(topId);

        e.getDrops().clear();

        if (winner != null && winner.isOnline()) {
            ItemStack spear = SpearItems.createSpear(tier);
            Map<Integer, ItemStack> leftover = winner.getInventory().addItem(spear);
            leftover.values().forEach(i -> winner.getWorld().dropItemNaturally(winner.getLocation(), i));
            Bukkit.broadcast(Component.text(winner.getName() + " dealt the most damage ("
                    + Math.round(topDamage) + ") and won the " + tier.display + " Spear!", NamedTextColor.GOLD));
        } else {
            // winner went offline, drop it where the boss died so it is not lost
            boss.getWorld().dropItemNaturally(boss.getLocation(), SpearItems.createSpear(tier));
            Bukkit.broadcast(Component.text("The top damager left, so the " + tier.display
                    + " Spear dropped on the ground.", NamedTextColor.YELLOW));
        }
    }
}
