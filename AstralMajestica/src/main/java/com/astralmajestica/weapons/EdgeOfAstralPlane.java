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
        lore.add(Component.text("  🌌 Void Cleave - Multi-target slash").color(secondaryColor));
        lore.add(Component.text("  🌌 Dimensional Sever - Ultimate slash").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌌 Potent Restock - 15th hit restores effects").color(secondaryColor));
        lore.add(Component.text("  🌌 Mark of Void - Hits mark enemies").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Dimensional Slash, Void Cleave, Dimensional Sever").color(primaryColor);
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
            case 1: return "Void Cleave";
            case 2: return "Dimensional Sever";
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
                useVoidCleave(player);
                break;
            case 2:
                useDimensionalSever(player);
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

    private void useVoidCleave(Player player) {
        if (isOnCooldown(player, "Void Cleave")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        playSound(player, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Create 3 slash arcs
            for (int arc = 0; arc < 3; arc++) {
                final int finalArc = arc;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    double arcOffset = (finalArc - 1) * 0.3;
                    Vector slashDir = direction.clone();
                    slashDir.setY(0).normalize();
                    
                    Location endLoc = eyeLoc.clone().add(slashDir.multiply(12));
                    
                    for (double i = 0; i <= 12; i += 0.2) {
                        Location point = eyeLoc.clone().add(slashDir.clone().multiply(i));
                        point.getWorld().spawnParticle(Particle.PORTAL, point, 12);
                        point.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, point, 10);
                        point.getWorld().spawnParticle(Particle.SQUID_INK, point, 8);
                    }
                    
                    for (Entity entity : player.getNearbyEntities(12, 12, 12)) {
                        if (entity != player) {
                            Location entityLoc = entity.getLocation();
                            Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                            double dot = slashDir.dot(toEntity);
                            
                            if (dot > 0.7 && entityLoc.distance(eyeLoc) <= 12) {
                                double damage = 25 + hitCounter * 2;
                                dealDamage(entity, damage);
                                
                                Vector knockback = slashDir.multiply(2);
                                knockback.setY(1);
                                entity.setVelocity(knockback);
                                
                                if (entity instanceof Player) {
                                    ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 150, 2, false, false));
                                    ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 150, 1, false, false));
                                }
                            }
                        }
                    }
                }, finalArc * 8);
            }
            
            playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.7f);
        }, 10);
        
        setCooldown(player, "Void Cleave", 22000);
    }

    private void useDimensionalSever(Player player) {
        if (isOnCooldown(player, "Dimensional Sever")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ENDERMAN_STARE, 1.0f, 0.7f);
        }, 20);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.6f);
        }, 40);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Ultimate dimensional slash
            Location endLoc = eyeLoc.clone().add(direction.multiply(20));
            
            for (double i = 0; i <= 20; i += 0.15) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.PORTAL, point, 25);
                point.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, point, 20);
                point.getWorld().spawnParticle(Particle.SQUID_INK, point, 15);
                point.getWorld().spawnParticle(Particle.EXPLOSION, point, 10);
            }
            
            for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector slashDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = slashDir.dot(toEntity);
                    
                    if (dot > 0.8 && entityLoc.distance(eyeLoc) <= 20) {
                        double damage = 55 + hitCounter * 3;
                        dealDamage(entity, damage);
                        
                        Vector knockback = direction.multiply(4);
                        knockback.setY(2);
                        entity.setVelocity(knockback);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 250, 4, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, 250, 3, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 250, 3, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 180, 0, false, false));
                        }
                    }
                }
            }
            
            // Reset hit counter
            hitCounter = 0;
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 2.5f, 0.3f);
            playSound(player, Sound.ENTITY_ENDER_DRAGON_DEATH, 1.0f, 0.5f);
        }, 60);
        
        setCooldown(player, "Dimensional Sever", 70000);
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

