package com.astralmajestica.weapons;

import com.astralmajestica.AstralMajestica;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class DemonLordsGreatAxe extends AstralWeapon {

    private boolean nextHitCreatesCrater = false;
    private int demonPower = 0;

    public DemonLordsGreatAxe(AstralMajestica plugin) {
        super(plugin, "Demon Lord's Great Axe", Material.MACE, "👹", 
              TextColor.color(128, 0, 128), TextColor.color(75, 0, 130), 
              Color.fromRGB(128, 0, 128));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  👹 Void Pull - Drag enemies to you").color(secondaryColor));
        lore.add(Component.text("  👹 Demon's Curse - Spread debilitating effects").color(secondaryColor));
        lore.add(Component.text("  👹 Abyssal Shield - Protective barrier").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  👹 Cursed Strikes - Hits apply wither").color(secondaryColor));
        lore.add(Component.text("  👹 Demon Power - Stacks enhance abilities").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Void Pull, Demon's Curse, Abyssal Shield").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Cursed Strikes, Demon Power").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Void Pull";
            case 1: return "Demon's Curse";
            case 2: return "Abyssal Shield";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useVoidPull(player);
                break;
            case 1:
                useDemonsCurse(player);
                break;
            case 2:
                useAbyssalShield(player);
                break;
        }
    }

    private void useVoidPull(Player player) {
        if (isOnCooldown(player, "Void Pull")) return;
        
        Location loc = player.getLocation();
        playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.6f);
        
        // Pull enemies towards player
        for (Entity entity : player.getNearbyEntities(12, 12, 12)) {
            if (entity != player) {
                Vector pullDirection = loc.toVector().subtract(entity.getLocation().toVector()).normalize().multiply(1.5);
                pullDirection.setY(0.5);
                entity.setVelocity(pullDirection);
                
                dealDamage(entity, 12 + demonPower);
                
                if (entity instanceof Player) {
                    ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 1, false, false));
                    ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 0, false, false));
                }
            }
        }
        
        // VFX
        for (int i = 0; i < 20; i++) {
            double angle = (i / 20.0) * 2 * Math.PI;
            double radius = 8;
            double x = loc.getX() + radius * Math.cos(angle);
            double z = loc.getZ() + radius * Math.sin(angle);
            Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + 1, z);
            particleLoc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 5);
            particleLoc.getWorld().spawnParticle(Particle.SQUID_INK, particleLoc, 3);
        }
        
        playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.7f);
        setCooldown(player, "Void Pull", 12000);
    }

    private void useDemonsCurse(Player player) {
        if (isOnCooldown(player, "Demon's Curse")) return;
        
        Location loc = player.getLocation();
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        // Apply curse to nearby enemies
        for (Entity entity : player.getNearbyEntities(15, 15, 15)) {
            if (entity != player) {
                dealDamage(entity, 15 + demonPower * 2);
                
                if (entity instanceof Player) {
                    int duration = 120 + demonPower * 20;
                    ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, duration, 1, false, false));
                    ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, duration, 2, false, false));
                    ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, duration, 1, false, false));
                    ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.POISON, duration, 0, false, false));
                }
            }
        }
        
        // VFX
        for (int i = 0; i < 30; i++) {
            final int finalI = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double radius = 5 + finalI * 0.3;
                for (int j = 0; j < 10; j++) {
                    double angle = (j / 10.0) * 2 * Math.PI;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + 1 + Math.random(), z);
                    particleLoc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 8);
                    particleLoc.getWorld().spawnParticle(Particle.SQUID_INK, particleLoc, 5);
                }
            }, finalI * 2);
        }
        
        playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.6f);
        setCooldown(player, "Demon's Curse", 20000);
    }

    private void useAbyssalShield(Player player) {
        if (isOnCooldown(player, "Abyssal Shield")) return;
        
        Location loc = player.getLocation();
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        // Create protective barrier
        int shieldDuration = 200 + demonPower * 30;
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, shieldDuration, 2 + demonPower, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, shieldDuration, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, shieldDuration, 1, false, false));
        
        // VFX - Shield dome
        for (int i = 0; i < 40; i++) {
            final int finalI = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double radius = 6;
                for (int j = 0; j < 12; j++) {
                    double angle = (j / 12.0) * 2 * Math.PI;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    double y = loc.getY() + 2 + Math.sin(finalI * 0.2) * 2;
                    Location particleLoc = new Location(loc.getWorld(), x, y, z);
                    particleLoc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 5);
                    particleLoc.getWorld().spawnParticle(Particle.END_ROD, particleLoc, 3);
                }
            }, finalI * 2);
        }
        
        playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.6f);
        setCooldown(player, "Abyssal Shield", 45000);
    }

    public void onHit(Player player, Entity target) {
        // Gain demon power on hit
        if (demonPower < 10) {
            demonPower++;
        }
        
        // Cursed strikes passive
        if (target instanceof Player) {
            int amplifier = demonPower;
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 80, 0, false, false));
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, amplifier, false, false));
        }
        
        // Mark target with glowing
        if (target instanceof Player) {
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 60, 0, false, false));
        }
        
        if (nextHitCreatesCrater) {
            Location hitLoc = target.getLocation();
            
            // Create crater visual
            for (int i = 0; i < 50; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * 8;
                double x = hitLoc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = hitLoc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = hitLoc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(hitLoc.getWorld(), x, y, z);
                
                hitLoc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 15);
                hitLoc.getWorld().spawnParticle(Particle.LAVA, particleLoc, 12);
                hitLoc.getWorld().spawnParticle(Particle.SMOKE, particleLoc, 10);
                hitLoc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 8);
            }
            
            // Damage nearby entities
            for (Entity entity : player.getNearbyEntities(8, 8, 8)) {
                if (entity != player) {
                    double damage = 35 + demonPower * 5;
                    dealDamage(entity, damage);
                    entity.setFireTicks(150);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(hitLoc.toVector()).normalize().multiply(3);
                    knockback.setY(2);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 2, false, false));
                    }
                }
            }
            
            nextHitCreatesCrater = false;
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.5f);
            playSound(player, Sound.ENTITY_WITHER_BREAK_BLOCK, 1.0f, 0.7f);
        }
    }

    public void applyPassive(Player player) {
        // Passive buffs
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, demonPower, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 200, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200, 0, false, false));
    }

    @Override
    public void applyPassive(Player player, boolean holdingWeapon) {
        int duration = holdingWeapon ? 180 : 140;
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, duration, demonPower, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, duration, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, duration, 0, false, false));
    }
}



