package dev.spearbosses;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;

public class AbilityListener implements Listener {

    private final JavaPlugin plugin;
    // player id + ":" + tier + ":" + slot -> time the cooldown ends
    private final Map<String, Long> cooldowns = new HashMap<>();

    public AbilityListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack hand = e.getItem();
        SpearTier tier = SpearItems.getSpearTier(hand);
        if (tier == null) return;

        Player p = e.getPlayer();
        int slot = p.isSneaking() ? 2 : 1;
        long cdSeconds = slot == 1 ? 8 : 15;

        String key = p.getUniqueId() + ":" + tier.name() + ":" + slot;
        long now = System.currentTimeMillis();
        long readyAt = cooldowns.getOrDefault(key, 0L);
        if (now < readyAt) {
            long left = (readyAt - now) / 1000 + 1;
            p.sendActionBar(Component.text("Cooldown: " + left + "s", NamedTextColor.RED));
            return;
        }
        cooldowns.put(key, now + cdSeconds * 1000);

        switch (tier) {
            case WOOD -> { if (slot == 1) quickDash(p); else splinterThrow(p); }
            case STONE -> { if (slot == 1) earthSpike(p); else stoneSkin(p); }
            case COPPER -> { if (slot == 1) chainLightning(p); else staticCharge(p); }
            case IRON -> { if (slot == 1) bladeStorm(p); else ironWall(p); }
            case GOLD -> { if (slot == 1) midasTouch(p); else greedPull(p); }
            case DIAMOND -> { if (slot == 1) crystalPierce(p); else prismShield(p); }
            case NETHERITE -> { if (slot == 1) infernoSlam(p); else witherLunge(p); }
        }
    }

    // ---------- helpers ----------

    private List<LivingEntity> nearby(Player p, double radius) {
        List<LivingEntity> out = new ArrayList<>();
        for (Entity en : p.getNearbyEntities(radius, radius, radius)) {
            if (en instanceof LivingEntity le && !(en instanceof ArmorStand)) out.add(le);
        }
        return out;
    }

    private LivingEntity lookTarget(Player p, double range) {
        var result = p.getWorld().rayTraceEntities(p.getEyeLocation(), p.getLocation().getDirection(),
                range, 0.6, en -> en instanceof LivingEntity && !en.equals(p));
        return result == null ? null : (LivingEntity) result.getHitEntity();
    }

    // ---------- WOOD ----------

    private void quickDash(Player p) {
        Vector v = p.getLocation().getDirection().setY(0.15).normalize().multiply(1.6);
        p.setVelocity(v);
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1f, 1.2f);
        p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 15, 0.3, 0.1, 0.3, 0.02);
    }

    private void splinterThrow(Player p) {
        LivingEntity t = lookTarget(p, 15);
        if (t == null) return;
        t.damage(6, p);
        // bleed: 4 ticks of damage over 4 seconds
        new BukkitRunnable() {
            int ticks = 0;
            public void run() {
                if (t.isDead() || ticks >= 4) { cancel(); return; }
                t.damage(1.5, p);
                t.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, t.getLocation().add(0, 1, 0), 3);
                ticks++;
            }
        }.runTaskTimer(plugin, 20, 20);
    }

    // ---------- STONE ----------

    private void earthSpike(Player p) {
        Location start = p.getLocation();
        Vector dir = start.getDirection().setY(0).normalize();
        new BukkitRunnable() {
            int step = 1;
            public void run() {
                if (step > 8) { cancel(); return; }
                Location l = start.clone().add(dir.clone().multiply(step));
                l.getWorld().spawnParticle(Particle.BLOCK, l, 20, 0.3, 0.5, 0.3, Material.STONE.createBlockData());
                l.getWorld().playSound(l, Sound.BLOCK_STONE_BREAK, 0.8f, 0.8f);
                for (Entity en : l.getWorld().getNearbyEntities(l, 1, 2, 1)) {
                    if (en instanceof LivingEntity le && !en.equals(p)) {
                        le.damage(5, p);
                        le.setVelocity(new Vector(0, 0.7, 0));
                    }
                }
                step++;
            }
        }.runTaskTimer(plugin, 0, 2);
    }

    private void stoneSkin(Player p) {
        p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 20 * 6, 1));
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_STONE_PLACE, 1f, 0.6f);
        p.getWorld().spawnParticle(Particle.BLOCK, p.getLocation().add(0, 1, 0), 40, 0.4, 0.8, 0.4, Material.STONE.createBlockData());
    }

    // ---------- COPPER ----------

    private void chainLightning(Player p) {
        LivingEntity first = lookTarget(p, 15);
        if (first == null) return;
        Set<UUID> hit = new HashSet<>();
        LivingEntity current = first;
        for (int i = 0; i < 4 && current != null; i++) {
            hit.add(current.getUniqueId());
            current.getWorld().strikeLightningEffect(current.getLocation());
            current.damage(6, p);
            LivingEntity next = null;
            double best = 8;
            for (Entity en : current.getNearbyEntities(8, 8, 8)) {
                if (en instanceof LivingEntity le && !hit.contains(le.getUniqueId()) && !en.equals(p)) {
                    double d = le.getLocation().distance(current.getLocation());
                    if (d < best) { best = d; next = le; }
                }
            }
            current = next;
        }
    }

    private void staticCharge(Player p) {
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.6f, 1.6f);
        p.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, p.getLocation().add(0, 1, 0), 60, 2, 1, 2, 0.1);
        for (LivingEntity le : nearby(p, 5)) {
            le.damage(4, p);
            le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 20 * 3, 2));
        }
    }

    // ---------- IRON ----------

    private void bladeStorm(Player p) {
        new BukkitRunnable() {
            int t = 0;
            public void run() {
                if (t >= 10 || !p.isOnline()) { cancel(); return; }
                Location c = p.getLocation().add(0, 1, 0);
                double angle = t * Math.PI / 2;
                for (int k = 0; k < 4; k++) {
                    double a = angle + k * Math.PI / 2;
                    c.getWorld().spawnParticle(Particle.SWEEP_ATTACK, c.clone().add(Math.cos(a) * 2.5, 0, Math.sin(a) * 2.5), 1);
                }
                for (LivingEntity le : nearby(p, 3)) le.damage(3, p);
                t++;
            }
        }.runTaskTimer(plugin, 0, 4);
    }

    private void ironWall(Player p) {
        p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 20 * 10, 2));
        p.getWorld().playSound(p.getLocation(), Sound.ITEM_ARMOR_EQUIP_IRON, 1f, 0.7f);
        for (LivingEntity le : nearby(p, 4)) {
            Vector push = le.getLocation().toVector().subtract(p.getLocation().toVector()).setY(0.3).normalize().multiply(1.2);
            le.setVelocity(push);
        }
    }

    // ---------- GOLD ----------

    private void midasTouch(Player p) {
        LivingEntity t = lookTarget(p, 12);
        if (t == null) return;
        t.damage(8, p);
        t.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 20 * 6, 1));
        t.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 20 * 6, 0));
        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 4, 1));
        t.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, t.getLocation().add(0, 1, 0), 30, 0.4, 0.8, 0.4);
    }

    private void greedPull(Player p) {
        for (LivingEntity le : nearby(p, 9)) {
            Vector pull = p.getLocation().toVector().subtract(le.getLocation().toVector()).normalize().multiply(1.3);
            le.setVelocity(pull);
        }
        p.getWorld().playSound(p.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.8f);
    }

    // ---------- DIAMOND ----------

    private void crystalPierce(Player p) {
        Location eye = p.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        Set<UUID> hit = new HashSet<>();
        for (double d = 1; d <= 20; d += 0.5) {
            Location l = eye.clone().add(dir.clone().multiply(d));
            if (l.getBlock().getType().isSolid()) break;
            l.getWorld().spawnParticle(Particle.END_ROD, l, 2, 0, 0, 0, 0);
            for (Entity en : l.getWorld().getNearbyEntities(l, 0.8, 0.8, 0.8)) {
                if (en instanceof LivingEntity le && !en.equals(p) && hit.add(le.getUniqueId())) {
                    le.damage(12, p);
                }
            }
        }
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1f, 1.5f);
    }

    private void prismShield(Player p) {
        p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 20 * 5, 2));
        p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 5, 1));
        p.getWorld().spawnParticle(Particle.END_ROD, p.getLocation().add(0, 1, 0), 50, 0.6, 1, 0.6, 0.05);
        p.getWorld().playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1f, 1.4f);
    }

    // ---------- NETHERITE ----------

    private void infernoSlam(Player p) {
        p.setVelocity(new Vector(0, 1.1, 0));
        new BukkitRunnable() {
            int ticks = 0;
            public void run() {
                ticks++;
                if (ticks > 3 && (p.isOnGround() || ticks > 40)) {
                    Location l = p.getLocation();
                    l.getWorld().spawnParticle(Particle.EXPLOSION, l, 3);
                    l.getWorld().spawnParticle(Particle.FLAME, l, 80, 2, 0.3, 2, 0.1);
                    l.getWorld().playSound(l, Sound.ENTITY_GENERIC_EXPLODE, 1f, 0.8f);
                    for (LivingEntity le : nearby(p, 6)) {
                        le.damage(14, p);
                        le.setFireTicks(20 * 5);
                    }
                    cancel();
                } else if (ticks == 8) {
                    p.setVelocity(new Vector(0, -2, 0));
                }
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    private void witherLunge(Player p) {
        Vector v = p.getLocation().getDirection().normalize().multiply(2.2);
        p.setVelocity(v);
        new BukkitRunnable() {
            int ticks = 0;
            public void run() {
                if (ticks >= 8 || !p.isOnline()) { cancel(); return; }
                p.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, p.getLocation().add(0, 1, 0), 10, 0.3, 0.5, 0.3, 0.02);
                for (LivingEntity le : nearby(p, 2)) {
                    le.damage(10, p);
                    le.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 20 * 5, 1));
                }
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 2);
    }
}
