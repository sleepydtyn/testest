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

public class CreationSplitter extends AstralWeapon {

    private double storedDamage = 0;
    private int soulCount = 0;

    public CreationSplitter(AstralMajestica plugin) {
        super(plugin, "Creation Splitter", Material.NETHERITE_SWORD, "💀", 
              TextColor.color(128, 0, 128), TextColor.color(50, 0, 50), 
              Color.fromRGB(128, 0, 128));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  💀 Soul Harvest - Absorb enemy souls").color(secondaryColor));
        lore.add(Component.text("  💀 Void Slash - Cleave through dimensions").color(secondaryColor));
        lore.add(Component.text("  💀 Soul Detonation - Release all souls").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  💀 Soul Collector - Store damage from kills").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Soul Harvest, Void Slash, Soul Detonation").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Soul Collector - Store damage from kills").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Soul Harvest";
            case 1: return "Void Slash";
            case 2: return "Soul Detonation";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useSoulHarvest(player);
                break;
            case 1:
                useVoidSlash(player);
                break;
            case 2:
                useSoulDetonation(player);
                break;
        }
    }

    private void useSoulHarvest(Player player) {
        if (isOnCooldown(player, "Soul Harvest")) return;
        
        Location loc = player.getLocation();
        
        // Ominous charge-up
        playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Dark vortex effect
            for (int i = 0; i < 20; i++) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    double angle = Math.random() * 2 * Math.PI;
                    double radius = 3 + Math.random() * 3;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + 1, z);
                    
                    loc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 5);
                    loc.getWorld().spawnParticle(Particle.SQUID_INK, particleLoc, 3);
                }, i * 2);
            }
            
            // Harvest souls from nearby entities
            for (Entity entity : player.getNearbyEntities(8, 8, 8)) {
                if (entity != player && entity instanceof org.bukkit.entity.LivingEntity) {
                    dealDamage(entity, 15);
                    markPlayer((Player) entity);
                    soulCount++;
                    storedDamage += 5;
                    
                    // Pull effect
                    Vector toPlayer = loc.toVector().subtract(entity.getLocation().toVector()).normalize().multiply(0.5);
                    entity.setVelocity(toPlayer);
                }
            }
            
            playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.7f);
        }, 20);
        
        setCooldown(player, "Soul Harvest", 15000);
    }

    private void useVoidSlash(Player player) {
        if (isOnCooldown(player, "Void Slash")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        // Ominous charge-up
        playSound(player, Sound.ENTITY_ENDERMAN_STARE, 1.0f, 0.8f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location endLoc = eyeLoc.clone().add(direction.multiply(15));
            
            // Create a void rift trail
            for (double i = 0; i <= 15; i += 0.5) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, point, 10);
                point.getWorld().spawnParticle(Particle.PORTAL, point, 5);
            }
            
            // Damage entities in the path
            for (Entity entity : player.getNearbyEntities(15, 15, 15)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector riftDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = riftDir.dot(toEntity);
                    
                    if (dot > 0.75 && entityLoc.distance(eyeLoc) <= 15) {
                        dealDamage(entity, 25);
                        // Apply wither effect
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 100, 1, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 2, false, false));
                        }
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.6f);
        }, 15);
        
        setCooldown(player, "Void Slash", 20000);
    }

    private void useSoulDetonation(Player player) {
        if (isOnCooldown(player, "Soul Detonation")) return;
        
        if (soulCount == 0) {
            player.sendMessage("§cNo souls to detonate!");
            return;
        }
        
        Location loc = player.getLocation();
        
        // Dramatic charge-up
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_WITHER_BREAK_BLOCK, 1.0f, 0.8f);
        }, 20);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Massive soul explosion
            double explosionRadius = 5 + soulCount;
            
            for (int i = 0; i < 50; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * explosionRadius;
                double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = loc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(loc.getWorld(), x, y, z);
                
                loc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 8);
                loc.getWorld().spawnParticle(Particle.SQUID_INK, particleLoc, 5);
                loc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 3);
            }
            
            // Deal massive damage based on souls
            for (Entity entity : player.getNearbyEntities(explosionRadius, explosionRadius, explosionRadius)) {
                if (entity != player) {
                    double damage = storedDamage + (soulCount * 10);
                    dealDamage(entity, damage);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 200, 2, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 100, 0, false, false));
                    }
                }
            }
            
            // Reset soul count
            soulCount = 0;
            storedDamage = 0;
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.3f);
        }, 40);
        
        setCooldown(player, "Soul Detonation", 30000);
    }

    protected void markPlayer(Player target) {
        if (target instanceof Player) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, false));
        }
    }

    public void onHit(Player player, Entity target) {
        // Store damage from hits
        storedDamage += 3;
        
        // Mark target with ominous glow
        if (target instanceof Player) {
            markPlayer((Player) target);
        }
    }
}

