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
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class TrueExcalibur extends AstralWeapon {

    private int grappleUses = 0;

    public TrueExcalibur(AstralMajestica plugin) {
        super(plugin, "True Excalibur", Material.NETHERITE_SWORD, "⚔", 
              TextColor.color(173, 216, 230), TextColor.color(0, 0, 139), 
              Color.fromRGB(173, 216, 230));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ⚔ Grapple Attack - Drag enemies from afar").color(secondaryColor));
        lore.add(Component.text("  ⚔ Golden Beam - Piercing light strikes").color(secondaryColor));
        lore.add(Component.text("  ⚔ Exalted Rupture - Devastating solar beam").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ⚔ Excalibur's Will - Eternal Strength II").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Grapple Attack, Golden Beam, Exalted Rupture").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Excalibur's Will - Infinite Strength II").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Grapple Attack";
            case 1: return "Golden Beam";
            case 2: return "Exalted Rupture";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useGrappleAttack(player);
                break;
            case 1:
                useGoldenBeam(player);
                break;
            case 2:
                useExaltedRupture(player);
                break;
        }
    }

    private void useGrappleAttack(Player player) {
        if (isOnCooldown(player, "Grapple Attack")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location targetLoc = eyeLoc.clone().add(direction.multiply(30));
        
        playSound(player, Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.0f, 1.2f);
        
        // Check if player is in air
        boolean inAir = !player.isOnGround();
        
        // Find if there's a player in the grapple path
        Entity targetEntity = null;
        double closestDistance = Double.MAX_VALUE;
        
        for (Entity entity : player.getNearbyEntities(30, 30, 30)) {
            if (entity != player && entity instanceof Player) {
                Location entityLoc = entity.getLocation();
                Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                double dot = direction.dot(toEntity);
                double distance = entityLoc.distance(eyeLoc);
                
                if (dot > 0.9 && distance < closestDistance) {
                    closestDistance = distance;
                    targetEntity = entity;
                }
            }
        }
        
        final Entity finalTargetEntity = targetEntity;
        final double finalClosestDistance = closestDistance;
        final Vector finalDirection = direction;
        final Player finalPlayer = player;
        final Location finalEyeLoc = eyeLoc;
        
        // Create chain-like grapple VFX
        com.astralmajestica.vfx.VFXShapes vfxShapes = new com.astralmajestica.vfx.VFXShapes(plugin);
        
        // Raycast to find ground/wall target
        org.bukkit.util.RayTraceResult rayTrace = finalEyeLoc.getWorld().rayTraceBlocks(finalEyeLoc, finalDirection, 30);
        Location hitLoc;
        if (rayTrace != null && rayTrace.getHitPosition() != null) {
            hitLoc = rayTrace.getHitPosition().toLocation(finalEyeLoc.getWorld());
        } else {
            hitLoc = finalEyeLoc.clone().add(finalDirection.multiply(30));
        }
        
        try {
            vfxShapes.createGrappleChain(finalEyeLoc, hitLoc, org.bukkit.Color.fromRGB(0, 100, 255), 20);
        } catch (Exception e) {
            // Fallback to simple particles if VFXShapes fails
            for (double i = 0; i <= 30; i += 0.5) {
                final double finalI = i;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    Location point = finalEyeLoc.clone().add(finalDirection.clone().multiply(finalI));
                    point.getWorld().spawnParticle(Particle.END_ROD, point, 2);
                    point.getWorld().spawnParticle(Particle.DUST, point, 1, new Particle.DustOptions(Color.fromRGB(0, 100, 255), 1.0f));
                }, (long)(i * 2));
            }
        }
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (inAir) {
                // Ground/wall slam variation with mace attribute
                playSound(finalPlayer, Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.5f, 0.8f);
                
                // Smooth grapple - freeze in air but move towards target
                Vector pullVelocity = finalDirection.multiply(1.5);
                pullVelocity.setY(-0.3);
                finalPlayer.setVelocity(pullVelocity);
                finalPlayer.setFallDistance(0);
                
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    // Check if player hit ground or wall
                    Location slamLoc = finalPlayer.getLocation();
                    boolean hitGround = finalPlayer.isOnGround();
                    
                    // Mace smash attack
                    for (Entity entity : finalPlayer.getNearbyEntities(8, 8, 8)) {
                        if (entity != finalPlayer) {
                            dealDamage(entity, 35);
                            
                            Vector knockback = entity.getLocation().toVector().subtract(slamLoc.toVector()).normalize().multiply(1.5);
                            knockback.setY(0.75);
                            entity.setVelocity(knockback);
                        }
                    }
                    
                    // Explosion VFX
                    for (int i = 0; i < 30; i++) {
                        double angle = Math.random() * 2 * Math.PI;
                        double radius = 2 + Math.random() * 6;
                        double x = slamLoc.getX() + radius * Math.cos(angle);
                        double z = slamLoc.getZ() + radius * Math.sin(angle);
                        Location particleLoc = new Location(slamLoc.getWorld(), x, slamLoc.getY() + 0.5, z);
                        
                        slamLoc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 5);
                        slamLoc.getWorld().spawnParticle(Particle.DUST, particleLoc, 3, new Particle.DustOptions(Color.fromRGB(0, 50, 200), 1.0f));
                    }
                    
                    playSound(finalPlayer, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.6f);
                    
                    // Send player forward and up (omnidirectional)
                    Vector launchVelocity = finalDirection.multiply(1.0);
                    launchVelocity.setY(1.0);
                    finalPlayer.setVelocity(launchVelocity);
                    
                }, 15);
            } else if (finalTargetEntity != null) {
                if (finalClosestDistance >= 10) {
                    // Drag player towards user
                    playSound(finalPlayer, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 1.0f);
                    
                    Vector pullVelocity = finalPlayer.getLocation().toVector().subtract(finalTargetEntity.getLocation().toVector()).normalize().multiply(1);
                    pullVelocity.setY(0.25);
                    finalTargetEntity.setVelocity(pullVelocity);
                    
                    dealDamage(finalTargetEntity, 15);
                } else {
                    // Close range - deal great damage
                    playSound(finalPlayer, Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.5f, 0.8f);
                    
                    dealDamage(finalTargetEntity, 50);
                    
                    Vector knockback = finalDirection.multiply(1.5);
                    knockback.setY(0.5);
                    finalTargetEntity.setVelocity(knockback);
                }
            } else {
                // No target hit - grapple to location
                playSound(finalPlayer, Sound.ENTITY_ITEM_BREAK, 0.8f, 1.0f);
                
                // Pull player towards target location
                Vector pullVelocity = finalDirection.multiply(1.5);
                pullVelocity.setY(0.3);
                finalPlayer.setVelocity(pullVelocity);
            }
            
            grappleUses++;
            if (grappleUses >= 5) {
                setCooldown(finalPlayer, "Grapple Attack", 20000);
                grappleUses = 0;
            }
        }, 20);
    }

    private void useGoldenBeam(Player player) {
        if (isOnCooldown(player, "Golden Beam")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location endLoc = eyeLoc.clone().add(direction.multiply(40));
        
        playSound(player, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 0.8f);
        
        // Fire the beam
        for (double i = 0; i <= 40; i += 0.2) {
            Location point = eyeLoc.clone().add(direction.clone().multiply(i));
            point.getWorld().spawnParticle(Particle.END_ROD, point, 5);
            point.getWorld().spawnParticle(Particle.DUST, point, 3, new Particle.DustOptions(Color.fromRGB(0, 150, 255), 1.0f));
        }
        
        for (Entity entity : player.getNearbyEntities(40, 40, 40)) {
            if (entity != player) {
                Location entityLoc = entity.getLocation();
                Vector beamDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                double dot = beamDir.dot(toEntity);
                
                if (dot > 0.85 && entityLoc.distance(eyeLoc) <= 40) {
                    dealDamage(entity, 25);
                    entity.setFireTicks(40);
                    
                    Vector knockback = direction.multiply(1);
                    knockback.setY(0.25);
                    entity.setVelocity(knockback);
                }
            }
        }
        
        playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.0f);
        setCooldown(player, "Golden Beam", 1000);
    }

    private void useExaltedRupture(Player player) {
        if (isOnCooldown(player, "Exalted Rupture")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location endLoc = eyeLoc.clone().add(direction.multiply(50));
        
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        // 5 second build-up with enchanting signs
        for (int i = 0; i < 100; i++) {
            final int finalI = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double progress = finalI / 100.0;
                
                // Spawn enchanting signs floating in
                double radius = 2 + progress * 8;
                for (int j = 0; j < 8; j++) {
                    double angle = (j / 8.0) * 2 * Math.PI + progress * Math.PI;
                    double x = eyeLoc.getX() + radius * Math.cos(angle);
                    double z = eyeLoc.getZ() + radius * Math.sin(angle);
                    double y = eyeLoc.getY() + 1 + Math.sin(progress * Math.PI * 2) * 2;
                    Location signLoc = new Location(eyeLoc.getWorld(), x, y, z);
                    
                    signLoc.getWorld().spawnParticle(Particle.ENCHANT, signLoc, 3);
                    signLoc.getWorld().spawnParticle(Particle.DUST, signLoc, 2, new Particle.DustOptions(Color.fromRGB(100, 200, 255), 1.0f));
                }
                
                // Build-up sounds
                if (finalI == 20) {
                    playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.7f);
                } else if (finalI == 50) {
                    playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.6f);
                } else if (finalI == 80) {
                    playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.8f);
                }
            }, finalI);
        }
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Massive beam
            for (double i = 0; i <= 50; i += 0.1) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.END_ROD, point, 15);
                point.getWorld().spawnParticle(Particle.DUST, point, 10, new Particle.DustOptions(Color.fromRGB(255, 255, 255), 1.0f));
                point.getWorld().spawnParticle(Particle.ENCHANT, point, 5);
            }
            
            // Devastating damage
            for (Entity entity : player.getNearbyEntities(50, 50, 50)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector beamDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = beamDir.dot(toEntity);
                    
                    if (dot > 0.8 && entityLoc.distance(eyeLoc) <= 50) {
                        dealDamage(entity, 80);
                        entity.setFireTicks(100);
                        
                        Vector knockback = direction.multiply(2);
                        knockback.setY(1);
                        entity.setVelocity(knockback);
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 3.0f, 0.2f);
            playSound(player, Sound.ENTITY_ENDER_DRAGON_DEATH, 1.0f, 0.5f);
        }, 100);
        
        setCooldown(player, "Exalted Rupture", 90000);
    }

    public void applyPassive(Player player) {
        player.addPotionEffect(new org.bukkit.potion.PotionEffect(
            org.bukkit.potion.PotionEffectType.STRENGTH, 
            Integer.MAX_VALUE, 1, false, false
        ));
    }

    @Override
    public void applyPassive(Player player, boolean holdingWeapon) {
        int duration = holdingWeapon ? 180 : 140;
        player.addPotionEffect(new org.bukkit.potion.PotionEffect(
            org.bukkit.potion.PotionEffectType.STRENGTH, 
            duration, 1, false, false
        ));
    }
}
