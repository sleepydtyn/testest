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

public class DivineAxeRhitta extends AstralWeapon {

    private int solarStacks = 0;

    public DivineAxeRhitta(AstralMajestica plugin) {
        super(plugin, "Divine Axe Rhitta", Material.MACE, "☀️", 
              TextColor.color(255, 165, 0), TextColor.color(255, 69, 0), 
              Color.fromRGB(255, 165, 0));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ☀️ Miniature Sun - Create burning sun").color(secondaryColor));
        lore.add(Component.text("  ☀️ Sun God's Judgment - Pillar of sunlight").color(secondaryColor));
        lore.add(Component.text("  ☀️ Solar Cataclysm - Ultimate destruction").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ☀️ Rising Heat - Hits grant Solar Stacks").color(secondaryColor));
        lore.add(Component.text("  ☀️ Solar Power - Strength during daytime").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Miniature Sun, Sun God's Judgment, Solar Cataclysm").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Rising Heat, Solar Power").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Miniature Sun";
            case 1: return "Sun God's Judgment";
            case 2: return "Solar Cataclysm";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useMiniatureSun(player);
                break;
            case 1:
                useSunGodsJudgment(player);
                break;
            case 2:
                useSolarCataclysm(player);
                break;
        }
    }

    private void useMiniatureSun(Player player) {
        if (isOnCooldown(player, "Miniature Sun")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location target = eyeLoc.clone().add(direction.multiply(15));
        
        // Charge-up
        playSound(player, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Create miniature sun with particles
            for (int i = 0; i < 100; i++) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    // Sun particles
                    for (int j = 0; j < 20; j++) {
                        double theta = Math.random() * 2 * Math.PI;
                        double phi = Math.random() * Math.PI;
                        double r = 3 + Math.random() * 2;
                        double x = target.getX() + r * Math.sin(phi) * Math.cos(theta);
                        double y = target.getY() + r * Math.sin(phi) * Math.sin(theta);
                        double z = target.getZ() + r * Math.cos(phi);
                        Location particleLoc = new Location(target.getWorld(), x, y, z);
                        
                        target.getWorld().spawnParticle(Particle.FLAME, particleLoc, 15);
                        target.getWorld().spawnParticle(Particle.LAVA, particleLoc, 10);
                        target.getWorld().spawnParticle(Particle.SMOKE_LARGE, particleLoc, 8);
                    }
                    
                    // Damage entities near the sun
                    for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
                        if (entity != player && entity.getLocation().distance(target) <= 8) {
                            dealDamage(entity, 8);
                            entity.setFireTicks(40);
                            
                            if (entity instanceof Player) {
                                ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 60, 0, false, false));
                                ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 1, false, false));
                            }
                        }
                    }
                }, i * 5);
            }
            
            // Final explosion
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                for (int i = 0; i < 50; i++) {
                    double theta = Math.random() * 2 * Math.PI;
                    double phi = Math.random() * Math.PI;
                    double r = Math.random() * 10;
                    double x = target.getX() + r * Math.sin(phi) * Math.cos(theta);
                    double y = target.getY() + r * Math.sin(phi) * Math.sin(theta);
                    double z = target.getZ() + r * Math.cos(phi);
                    Location particleLoc = new Location(target.getWorld(), x, y, z);
                    
                    target.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 10);
                    target.getWorld().spawnParticle(Particle.FLAME, particleLoc, 20);
                    target.getWorld().spawnParticle(Particle.LAVA, particleLoc, 15);
                }
                
                for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
                    if (entity != player && entity.getLocation().distance(target) <= 10) {
                        dealDamage(entity, 35);
                        entity.setFireTicks(100);
                        
                        Vector knockback = entity.getLocation().toVector().subtract(target.toVector()).normalize().multiply(3);
                        knockback.setY(1.5);
                        entity.setVelocity(knockback);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 150, 1, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 150, 2, false, false));
                        }
                    }
                }
                
                playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.3f);
            }, 500);
        }, 20);
        
        setCooldown(player, "Miniature Sun", 35000);
    }

    private void useSunGodsJudgment(Player player) {
        if (isOnCooldown(player, "Sun God's Judgment")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        // Charge-up
        playSound(player, Sound.ENTITY_EVOKER_PREPARE_SUMMON, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location endLoc = eyeLoc.clone().add(direction.multiply(25));
            
            // Create pillar of sunlight
            for (double i = 0; i <= 25; i += 0.5) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.FLAME, point, 20);
                point.getWorld().spawnParticle(Particle.LAVA, point, 15);
                point.getWorld().spawnParticle(Particle.SMOKE_LARGE, point, 10);
            }
            
            // Damage in the path
            for (Entity entity : player.getNearbyEntities(25, 25, 25)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector beamDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = beamDir.dot(toEntity);
                    
                    if (dot > 0.8 && entityLoc.distance(eyeLoc) <= 25) {
                        dealDamage(entity, 40);
                        entity.setFireTicks(120);
                        
                        Vector knockback = direction.multiply(2.5);
                        knockback.setY(1);
                        entity.setVelocity(knockback);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 2, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 3, false, false));
                        }
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.5f);
        }, 25);
        
        setCooldown(player, "Sun God's Judgment", 25000);
    }

    private void useSolarCataclysm(Player player) {
        if (isOnCooldown(player, "Solar Cataclysm")) return;
        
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
                loc.getWorld().spawnParticle(Particle.SMOKE_LARGE, particleLoc, 15);
                loc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 10);
            }
            
            // Devastating damage
            for (Entity entity : player.getNearbyEntities(30, 30, 30)) {
                if (entity != player) {
                    dealDamage(entity, 70);
                    entity.setFireTicks(200);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(5);
                    knockback.setY(3);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 300, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 300, 4, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 200, 0, false, false));
                    }
                }
            }
            
            // Heal player
            player.setHealth(Math.min(player.getHealth() + 15, player.getMaxHealth()));
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 3.0f, 0.2f);
            playSound(player, Sound.ENTITY_ENDER_DRAGON_DEATH, 1.0f, 0.5f);
        }, 70);
        
        setCooldown(player, "Solar Cataclysm", 90000);
    }

    private Player getNearestPlayer(Player player) {
        Player nearest = null;
        double nearestDist = 20;
        
        for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
            if (entity instanceof Player && entity != player) {
                double dist = entity.getLocation().distance(player.getLocation());
                if (dist < nearestDist) {
                    nearestDist = dist;
                    nearest = (Player) entity;
                }
            }
        }
        
        return nearest;
    }

    public void onHit(Player player, Entity target) {
        solarStacks = Math.min(solarStacks + 1, 10);
        
        double bonusDamage = solarStacks * 0.5;
        dealDamage(target, bonusDamage);
        
        // Hit indication - glowing effect
        if (target instanceof Player) {
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 60, 0, false, false));
        }
    }

    public void applyPassive(Player player) {
        long time = player.getWorld().getTime();
        boolean isDay = time >= 0 && time < 12000;
        
        if (isDay) {
            double noon = 6000;
            double distanceFromNoon = Math.abs(time - noon);
            double strengthLevel = Math.max(0, 3 - (distanceFromNoon / 3000));
            
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, (int) strengthLevel, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200, 0, false, false));
        }
    }
}
