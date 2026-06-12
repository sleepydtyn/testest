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

public class Sunbreak extends AstralWeapon {

    private int consecutiveHits = 0;
    private long lastHitTime = 0;

    public Sunbreak(AstralMajestica plugin) {
        super(plugin, "Sunbreak", Material.NETHERITE_SPEAR, "☀️", 
              TextColor.color(255, 165, 0), TextColor.color(255, 69, 0), 
              Color.fromRGB(255, 165, 0));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ☀️ Solar Beam - Piercing sunlight beam").color(secondaryColor));
        lore.add(Component.text("  ☀️ Solar Strike - Pillars of sunlight").color(secondaryColor));
        lore.add(Component.text("  ☀️ Supernova - Ultimate solar explosion").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ☀️ Escalating Fury - Consecutive hits increase damage").color(secondaryColor));
        lore.add(Component.text("  ☀️ Solar Aura - Burning aura around holder").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Solar Beam, Solar Strike, Supernova").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Escalating Fury, Solar Aura").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Solar Beam";
            case 1: return "Solar Strike";
            case 2: return "Supernova";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useSolarBeam(player);
                break;
            case 1:
                useSolarStrike(player);
                break;
            case 2:
                useSupernova(player);
                break;
        }
    }

    private void useSolarBeam(Player player) {
        if (isOnCooldown(player, "Solar Beam")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location endLoc = eyeLoc.clone().add(direction.multiply(25));
        
        playSound(player, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (double i = 0; i <= 25; i += 0.2) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.FLAME, point, 25);
                point.getWorld().spawnParticle(Particle.LAVA, point, 18);
                point.getWorld().spawnParticle(Particle.SMOKE, point, 12);
            }
            
            for (Entity entity : player.getNearbyEntities(25, 25, 25)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector beamDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = beamDir.dot(toEntity);
                    
                    if (dot > 0.85 && entityLoc.distance(eyeLoc) <= 25) {
                        double damage = 35 + consecutiveHits * 3;
                        if (entity.getFireTicks() > 0) {
                            damage += 15;
                        }
                        dealDamage(entity, damage);
                        entity.setFireTicks(120);
                        
                        Vector knockback = direction.multiply(1.25);
                        knockback.setY(0.6);
                        entity.setVelocity(knockback);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 120, 2, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 1, false, false));
                        }
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.7f);
        }, 5);
        
        setCooldown(player, "Solar Beam", 18000);
    }

    private void useSolarStrike(Player player) {
        if (isOnCooldown(player, "Solar Strike")) return;
        
        Location center = player.getLocation();
        playSound(player, Sound.ENTITY_BLAZE_BURN, 1.0f, 0.7f);
        
        for (int i = 0; i < 10; i++) {
            final int finalI = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double angle = (finalI / 10.0) * 2 * Math.PI;
                double radius = 6;
                double x = center.getX() + radius * Math.cos(angle);
                double z = center.getZ() + radius * Math.sin(angle);
                Location pillarLoc = new Location(center.getWorld(), x, center.getY(), z);
                
                for (int j = 0; j < 25; j++) {
                    final int finalJ = j;
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        double height = finalJ * 0.6;
                        Location point = pillarLoc.clone().add(0, height, 0);
                        point.getWorld().spawnParticle(Particle.FLAME, point, 20);
                        point.getWorld().spawnParticle(Particle.LAVA, point, 15);
                        point.getWorld().spawnParticle(Particle.SMOKE, point, 10);
                    }, finalJ * 2);
                }
                
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    for (Entity entity : player.getNearbyEntities(12, 12, 12)) {
                        if (entity != player && entity.getLocation().distance(pillarLoc) <= 5) {
                            double damage = 28 + consecutiveHits * 3;
                            dealDamage(entity, damage);
                            entity.setFireTicks(150);
                            
                            Vector knockback = entity.getLocation().toVector().subtract(pillarLoc.toVector()).normalize().multiply(1);
                            knockback.setY(0.75);
                            entity.setVelocity(knockback);
                            
                            if (entity instanceof Player) {
                                ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 120, 2, false, false));
                                ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 1, false, false));
                            }
                        }
                    }
                }, 50);
            }, finalI * 6);
        }
        
        playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.2f, 0.6f);
        setCooldown(player, "Solar Strike", 22000);
    }

    private void useSupernova(Player player) {
        if (isOnCooldown(player, "Supernova")) return;
        
        Location loc = player.getLocation();
        
        // Ultimate charge-up
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_BLAZE_BURN, 1.0f, 0.7f);
        }, 30);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.6f);
        }, 50);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Massive solar explosion
            for (int i = 0; i < 200; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * 30;
                double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = loc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(loc.getWorld(), x, y, z);
                
                loc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 25);
                loc.getWorld().spawnParticle(Particle.LAVA, particleLoc, 20);
                loc.getWorld().spawnParticle(Particle.SMOKE, particleLoc, 15);
                loc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 10);
            }
            
            // Devastating damage
            for (Entity entity : player.getNearbyEntities(30, 30, 30)) {
                if (entity != player) {
                    double damage = 55 + consecutiveHits * 5;
                    dealDamage(entity, damage);
                    entity.setFireTicks(200);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(2.5);
                    knockback.setY(1.5);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 300, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 300, 4, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 200, 0, false, false));
                    }
                }
            }
            
            // Reset consecutive hits
            consecutiveHits = 0;
            
            // Buff player
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 400, 2, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 400, 2, false, false));
            player.setHealth(Math.min(player.getHealth() + 8, player.getMaxHealth()));
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 3.0f, 0.2f);
            playSound(player, Sound.ENTITY_ENDER_DRAGON_DEATH, 1.0f, 0.5f);
        }, 70);
        
        setCooldown(player, "Supernova", 70000);
    }

    public void onHit(Player player, Entity target) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastHitTime > 3000) {
            consecutiveHits = 0;
        }
        
        consecutiveHits = Math.min(consecutiveHits + 1, 10);
        lastHitTime = currentTime;
        
        double bonusDamage = consecutiveHits * 2;
        dealDamage(target, bonusDamage);
        
        // Mark target with glowing
        if (target instanceof Player) {
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 60, 0, false, false));
        }
    }

    public void applyPassive(Player player) {
        // Solar aura - burn nearby enemies
        Location loc = player.getLocation();
        
        for (Entity entity : player.getNearbyEntities(5, 5, 5)) {
            if (entity != player) {
                entity.setFireTicks(40);
                dealDamage(entity, 3);
            }
        }
        
        // Passive buffs
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, 0, false, false));
    }

    @Override
    public void applyPassive(Player player, boolean holdingWeapon) {
        int duration = holdingWeapon ? 180 : 140;
        
        // Solar aura - burn nearby enemies (only when holding)
        if (holdingWeapon) {
            Location loc = player.getLocation();
            
            for (Entity entity : player.getNearbyEntities(5, 5, 5)) {
                if (entity != player) {
                    entity.setFireTicks(40);
                    dealDamage(entity, 3);
                }
            }
        }
        
        // Passive buffs
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, duration, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, duration, 0, false, false));
    }
}

