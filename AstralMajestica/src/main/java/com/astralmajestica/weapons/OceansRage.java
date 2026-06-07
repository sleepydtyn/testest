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

public class OceansRage extends AstralWeapon {

    public OceansRage(AstralMajestica plugin) {
        super(plugin, "Ocean's Rage", Material.NETHERITE_SPEAR, "🌊", 
              TextColor.color(0, 191, 255), TextColor.color(0, 100, 200), 
              Color.fromRGB(0, 191, 255));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌊 Tidal Wave - Massive water surge").color(secondaryColor));
        lore.add(Component.text("  🌊 Maelstrom - Devastating vortex").color(secondaryColor));
        lore.add(Component.text("  🌊 Poseidon's Wrath - Ultimate ocean power").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌊 Ocean's Blessing - Water mastery").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Tidal Wave, Maelstrom, Poseidon's Wrath").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Ocean's Blessing - Water mastery").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Tidal Wave";
            case 1: return "Maelstrom";
            case 2: return "Poseidon's Wrath";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useTidalWave(player);
                break;
            case 1:
                useMaelstrom(player);
                break;
            case 2:
                usePoseidonsWrath(player);
                break;
        }
    }

    private void useTidalWave(Player player) {
        if (isOnCooldown(player, "Tidal Wave")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        // Charge-up
        playSound(player, Sound.ENTITY_PLAYER_SPLASH, 1.0f, 0.8f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location endLoc = eyeLoc.clone().add(direction.multiply(20));
            
            // Create water wave trail
            for (double i = 0; i <= 20; i += 0.5) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.DRIPPING_WATER, point, 15);
                point.getWorld().spawnParticle(Particle.BUBBLE, point, 10);
                point.getWorld().spawnParticle(Particle.SPLASH, point, 8);
            }
            
            // Damage and knockback
            for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector waveDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = waveDir.dot(toEntity);
                    
                    if (dot > 0.7 && entityLoc.distance(eyeLoc) <= 20) {
                        dealDamage(entity, 25);
                        
                        Vector knockback = direction.multiply(3);
                        knockback.setY(1);
                        entity.setVelocity(knockback);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 150, 2, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 150, 1, false, false));
                        }
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_PLAYER_SPLASH, 1.5f, 0.6f);
        }, 15);
        
        setCooldown(player, "Tidal Wave", 20000);
    }

    private void useMaelstrom(Player player) {
        if (isOnCooldown(player, "Maelstrom")) return;
        
        Location center = player.getLocation();
        
        // Dramatic charge-up
        playSound(player, Sound.ENTITY_PLAYER_SWIM, 1.0f, 0.7f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Create spinning vortex
            for (int rotation = 0; rotation < 20; rotation++) {
                final int finalRotation = rotation;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    for (int i = 0; i < 40; i++) {
                        double angle = (i / 40.0) * 2 * Math.PI + (finalRotation * 0.3);
                        double radius = 3 + (finalRotation * 0.3);
                        double x = center.getX() + radius * Math.cos(angle);
                        double z = center.getZ() + radius * Math.sin(angle);
                        Location particleLoc = new Location(center.getWorld(), x, center.getY() + Math.random() * 3, z);
                        
                        center.getWorld().spawnParticle(Particle.DRIPPING_WATER, particleLoc, 8);
                        center.getWorld().spawnParticle(Particle.BUBBLE, particleLoc, 6);
                        center.getWorld().spawnParticle(Particle.SPLASH, particleLoc, 4);
                    }
                    
                    // Pull enemies in
                    for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
                        if (entity != player) {
                            Vector toCenter = center.toVector().subtract(entity.getLocation().toVector()).normalize();
                            entity.setVelocity(toCenter.multiply(0.8));
                        }
                    }
                }, rotation * 5);
            }
            
            // Damage after vortex
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                for (Entity entity : player.getNearbyEntities(8, 8, 8)) {
                    if (entity != player) {
                        dealDamage(entity, 30);
                        
                        Vector pushAway = entity.getLocation().toVector().subtract(center.toVector()).normalize();
                        pushAway.setY(2);
                        entity.setVelocity(pushAway.multiply(2.5));
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 3, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 2, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 200, 0, false, false));
                        }
                    }
                }
                
                playSound(player, Sound.ENTITY_PLAYER_SPLASH, 2.0f, 0.5f);
                playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.7f);
            }, 100);
        }, 20);
        
        setCooldown(player, "Maelstrom", 30000);
    }

    private void usePoseidonsWrath(Player player) {
        if (isOnCooldown(player, "Poseidon's Wrath")) return;
        
        Location loc = player.getLocation();
        
        // Ultimate charge-up
        playSound(player, Sound.ENTITY_ELDER_GUARDIAN_CURSE, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ELDER_GUARDIAN_DEATH, 1.0f, 0.7f);
        }, 30);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Massive ocean explosion
            for (int i = 0; i < 150; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * 20;
                double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = loc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(loc.getWorld(), x, y, z);
                
                loc.getWorld().spawnParticle(Particle.DRIPPING_WATER, particleLoc, 15);
                loc.getWorld().spawnParticle(Particle.BUBBLE, particleLoc, 12);
                loc.getWorld().spawnParticle(Particle.SPLASH, particleLoc, 10);
                loc.getWorld().spawnParticle(Particle.FALLING_WATER, particleLoc, 8);
            }
            
            // Devastating damage
            for (Entity entity : player.getNearbyEntities(25, 25, 25)) {
                if (entity != player) {
                    dealDamage(entity, 50);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(4);
                    knockback.setY(2.5);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 300, 4, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 300, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 300, 0, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, 300, 0, false, false));
                    }
                }
            }
            
            // Heal player
            player.setHealth(Math.min(player.getHealth() + 10, player.getMaxHealth()));
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.4f);
            playSound(player, Sound.ENTITY_PLAYER_SPLASH, 2.5f, 0.5f);
        }, 60);
        
        setCooldown(player, "Poseidon's Wrath", 60000);
    }

    public void applyPassive(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, Integer.MAX_VALUE, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, Integer.MAX_VALUE, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.CONDUIT_POWER, Integer.MAX_VALUE, 0, false, false));
    }
}
