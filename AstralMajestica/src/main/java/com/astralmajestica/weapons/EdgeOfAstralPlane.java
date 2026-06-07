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

public class EdgeOfAstralPlane extends AstralWeapon {

    private int hitCounter = 0;
    private long lastHitTime = 0;

    public EdgeOfAstralPlane(AstralMajestica plugin) {
        super(plugin, "Edge of the Astral Plane", Material.NETHERITE_SWORD, "🌌", 
              TextColor.color(128, 0, 128), TextColor.color(255, 0, 0), 
              Color.fromRGB(128, 0, 128));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌌 Dimensional Slash - Anime-style slice").color(secondaryColor));
        lore.add(Component.text("  🌌 Void Pull - Drag and freeze enemies").color(secondaryColor));
        lore.add(Component.text("  🌌 Void Collapse - Ultimate dimensional destruction").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌌 Potent Restock - 15th hit restores effects").color(secondaryColor));
        lore.add(Component.text("  🌌 Mark of Void - Hits mark enemies").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Dimensional Slash, Void Pull, Void Collapse").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passives: Potent Restock, Mark of Void").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Dimensional Slash";
            case 1: return "Void Pull";
            case 2: return "Void Collapse";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useDimensionalSlash(player);
                break;
            case 1:
                useVoidPull(player);
                break;
            case 2:
                useVoidCollapse(player);
                break;
        }
    }

    private void useDimensionalSlash(Player player) {
        if (isOnCooldown(player, "Dimensional Slash")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location endLoc = eyeLoc.clone().add(direction.multiply(15));
        
        // Create dimensional slash visual
        for (double i = 0; i <= 15; i += 0.3) {
            Location point = eyeLoc.clone().add(direction.clone().multiply(i));
            point.getWorld().spawnParticle(Particle.PORTAL, point, 15);
            point.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, point, 12);
            point.getWorld().spawnParticle(Particle.SQUID_INK, point, 8);
        }
        
        // Damage in the slash path
        for (Entity entity : player.getNearbyEntities(15, 15, 15)) {
            if (entity != player) {
                Location entityLoc = entity.getLocation();
                Vector slashDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                double dot = slashDir.dot(toEntity);
                
                if (dot > 0.75 && entityLoc.distance(eyeLoc) <= 15) {
                    dealDamage(entity, 30);
                    
                    Vector knockback = direction.multiply(2.5);
                    knockback.setY(1);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 200, 1, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 1, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 1, false, false));
                    }
                }
            }
        }
        
        playSound(player, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 0.5f);
        playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.8f);
        setCooldown(player, "Dimensional Slash", 20000);
    }

    private void useVoidPull(Player player) {
        if (isOnCooldown(player, "Void Pull")) return;
        
        Location center = player.getLocation();
        
        // Create void pull visual
        for (int i = 0; i < 30; i++) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                for (int j = 0; j < 20; j++) {
                    double angle = Math.random() * 2 * Math.PI;
                    double radius = 5 + Math.random() * 5;
                    double x = center.getX() + radius * Math.cos(angle);
                    double z = center.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(center.getWorld(), x, center.getY() + Math.random() * 3, z);
                    
                    center.getWorld().spawnParticle(Particle.PORTAL, particleLoc, 8);
                    center.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 6);
                }
                
                // Pull enemies in
                for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
                    if (entity != player) {
                        Vector toCenter = center.toVector().subtract(entity.getLocation().toVector()).normalize();
                        entity.setVelocity(toCenter.multiply(0.8));
                    }
                }
            }, i * 3);
        }
        
        // Freeze and damage after pull
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Entity entity : player.getNearbyEntities(8, 8, 8)) {
                if (entity != player) {
                    dealDamage(entity, 25);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 5, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 200, 2, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 2, false, false));
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.7f);
        }, 90);
        
        playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);
        setCooldown(player, "Void Pull", 25000);
    }

    private void useVoidCollapse(Player player) {
        if (isOnCooldown(player, "Void Collapse")) return;
        
        Location loc = player.getLocation();
        
        // Ultimate charge-up
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ENDERMAN_STARE, 1.0f, 0.7f);
        }, 30);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.6f);
        }, 50);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Massive void collapse
            for (int i = 0; i < 200; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * 30;
                double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = loc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(loc.getWorld(), x, y, z);
                
                loc.getWorld().spawnParticle(Particle.PORTAL, particleLoc, 20);
                loc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 15);
                loc.getWorld().spawnParticle(Particle.SQUID_INK, particleLoc, 12);
                loc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 8);
            }
            
            // Devastating damage
            for (Entity entity : player.getNearbyEntities(30, 30, 30)) {
                if (entity != player) {
                    dealDamage(entity, 65);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(5);
                    knockback.setY(3);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 300, 5, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 300, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 300, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 200, 0, false, false));
                    }
                }
            }
            
            // Reset hit counter
            hitCounter = 0;
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 3.0f, 0.2f);
            playSound(player, Sound.ENTITY_ENDER_DRAGON_DEATH, 1.0f, 0.5f);
        }, 70);
        
        setCooldown(player, "Void Collapse", 90000);
    }

    public void onHit(Player player, Entity target) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastHitTime > 5000) {
            hitCounter = 0;
        }
        
        hitCounter++;
        lastHitTime = currentTime;
        
        if (hitCounter % 15 == 0 && !isOnCooldown(player, "Potent Restock")) {
            if (player.getActivePotionEffects().isEmpty()) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 1200, 2, false, false));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 1200, 1, false, false));
                player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 1200, 0, false, false));
                player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 1200, 0, false, false));
            } else {
                for (PotionEffect effect : player.getActivePotionEffects()) {
                    player.addPotionEffect(new PotionEffect(effect.getType(), 
                        effect.getDuration() + 600, effect.getAmplifier(), false, false));
                }
            }
            setCooldown(player, "Potent Restock", 30000);
        }
        
        markPlayer((Player) target);
    }

    protected void markPlayer(Player target) {
        if (target instanceof Player) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, false));
        }
    }
}

