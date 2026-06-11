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

public class Worldbreaker extends AstralWeapon {

    public Worldbreaker(AstralMajestica plugin) {
        super(plugin, "Worldbreaker", Material.MACE, "⚔", 
              TextColor.color(255, 100, 0), TextColor.color(255, 50, 0), 
              Color.fromRGB(255, 100, 0));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ⚔ Meteor Smash - Descend from heavens").color(secondaryColor));
        lore.add(Component.text("  ⚔ Earthquake - Shatter the ground").color(secondaryColor));
        lore.add(Component.text("  ⚔ Final Impact - Ultimate destruction").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ⚔ Titan's Strength - Unmatched power").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Meteor Smash, Earthquake, Final Impact").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Titan's Strength - Unmatched power").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Meteor Smash";
            case 1: return "Earthquake";
            case 2: return "Final Impact";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useMeteorSmash(player);
                break;
            case 1:
                useEarthquake(player);
                break;
            case 2:
                useFinalImpact(player);
                break;
        }
    }

    private void useMeteorSmash(Player player) {
        if (isOnCooldown(player, "Meteor Smash")) return;
        
        Location start = player.getLocation();
        
        // Anime-style charge-up
        playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.8f);
        }, 10);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Launch into sky
            Vector up = new Vector(0, 4, 0);
            player.setVelocity(up);
            player.setFallDistance(0);
            
            // Create meteor trail
            for (int i = 0; i < 30; i++) {
                final int finalI = i;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    Location loc = player.getLocation();
                    loc.getWorld().spawnParticle(Particle.ASH, loc, 15);
                    loc.getWorld().spawnParticle(Particle.SMOKE, loc, 10);
                    loc.getWorld().spawnParticle(Particle.DUST, loc, 5, new Particle.DustOptions(org.bukkit.Color.fromRGB(50, 50, 50), 1.0f));
                }, finalI * 2);
            }
        }, 20);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Smash down
            Location impactLoc = player.getLocation();
            Vector down = new Vector(0, -8, 0);
            player.setVelocity(down);
            
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                Location finalLoc = player.getLocation();
                
                // Massive impact
                for (int i = 0; i < 100; i++) {
                    double angle = Math.random() * 2 * Math.PI;
                    double radius = Math.random() * 15;
                    double x = finalLoc.getX() + radius * Math.cos(angle);
                    double z = finalLoc.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(finalLoc.getWorld(), x, finalLoc.getY(), z);
                    
                    finalLoc.getWorld().spawnParticle(Particle.ASH, particleLoc, 10);
                    finalLoc.getWorld().spawnParticle(Particle.SMOKE, particleLoc, 20);
                    finalLoc.getWorld().spawnParticle(Particle.DUST, particleLoc, 15, new Particle.DustOptions(org.bukkit.Color.fromRGB(40, 40, 40), 1.0f));
                }
                
                // Damage and knockback
                for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
                    if (entity != player) {
                        dealDamage(entity, 40);
                        
                        Vector knockback = entity.getLocation().toVector().subtract(finalLoc.toVector()).normalize().multiply(4);
                        knockback.setY(2);
                        entity.setVelocity(knockback);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 3, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 2, false, false));
                        }
                    }
                }
                
                playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.3f);
                playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.7f);
            }, 10);
        }, 60);
        
        setCooldown(player, "Meteor Smash", 25000);
    }

    private void useEarthquake(Player player) {
        if (isOnCooldown(player, "Earthquake")) return;
        
        Location loc = player.getLocation();
        
        // Dramatic charge-up
        playSound(player, Sound.ENTITY_WITHER_BREAK_BLOCK, 1.0f, 0.8f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Shake effect with particles
            for (int wave = 0; wave < 5; wave++) {
                final int finalWave = wave;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    for (int i = 0; i < 50; i++) {
                        double angle = Math.random() * 2 * Math.PI;
                        double radius = 5 + finalWave * 3;
                        double x = loc.getX() + radius * Math.cos(angle);
                        double z = loc.getZ() + radius * Math.sin(angle);
                        Location particleLoc = new Location(loc.getWorld(), x, loc.getY(), z);
                        
                        loc.getWorld().spawnParticle(Particle.BLOCK, particleLoc, 5, org.bukkit.Material.COAL_BLOCK.createBlockData());
                        loc.getWorld().spawnParticle(Particle.ASH, particleLoc, 10);
                    }
                    
                    // Damage in expanding rings
                    for (Entity entity : player.getNearbyEntities(5 + finalWave * 3, 5, 5 + finalWave * 3)) {
                        if (entity != player) {
                            dealDamage(entity, 15 + finalWave * 5);
                            
                            if (entity instanceof Player) {
                                ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 1 + finalWave, false, false));
                            }
                        }
                    }
                    
                    playSound(player, Sound.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR, 0.8f, 1.0f);
                }, finalWave * 10);
            }
        }, 15);
        
        setCooldown(player, "Earthquake", 20000);
    }

    private void useFinalImpact(Player player) {
        if (isOnCooldown(player, "Final Impact")) return;
        
        Location loc = player.getLocation();
        
        // Ultimate charge-up sequence
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.7f);
        }, 20);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.6f);
        }, 40);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Screen shake effect
            for (int i = 0; i < 20; i++) {
                final int finalI = i;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    player.teleport(loc.clone().add((Math.random() - 0.5) * 0.5, 0, (Math.random() - 0.5) * 0.5));
                }, finalI * 2);
            }
            
            // Massive explosion
            for (int i = 0; i < 200; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * 25;
                double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = loc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(loc.getWorld(), x, y, z);
                
                loc.getWorld().spawnParticle(Particle.ASH, particleLoc, 15);
                loc.getWorld().spawnParticle(Particle.SMOKE, particleLoc, 25);
                loc.getWorld().spawnParticle(Particle.DUST, particleLoc, 10, new Particle.DustOptions(org.bukkit.Color.fromRGB(30, 30, 30), 1.0f));
                loc.getWorld().spawnParticle(Particle.SMOKE, particleLoc, 20);
            }
            
            // Devastating damage
            for (Entity entity : player.getNearbyEntities(30, 30, 30)) {
                if (entity != player) {
                    dealDamage(entity, 60);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(5);
                    knockback.setY(3);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 300, 4, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 300, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 200, 0, false, false));
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 3.0f, 0.2f);
            playSound(player, Sound.ENTITY_ENDER_DRAGON_DEATH, 1.0f, 0.5f);
        }, 60);
        
        setCooldown(player, "Final Impact", 60000);
    }

    public void applyPassive(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 2, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    public void applyPassive(Player player, boolean holdingWeapon) {
        int duration = holdingWeapon ? 180 : 140;
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, duration, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, duration, 2, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, duration, 0, false, false));
    }
}

