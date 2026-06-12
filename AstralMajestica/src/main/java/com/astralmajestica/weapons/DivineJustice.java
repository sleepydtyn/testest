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

public class DivineJustice extends AstralWeapon {

    private int justiceStacks = 0;

    public DivineJustice(AstralMajestica plugin) {
        super(plugin, "Divine Justice", Material.NETHERITE_SPEAR, "⚡", 
              TextColor.color(255, 255, 255), TextColor.color(200, 200, 255), 
              Color.fromRGB(255, 255, 255));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ⚡ Lightning Dash - Swift electrifying strike").color(secondaryColor));
        lore.add(Component.text("  ⚡ Divine Beam - Piercing holy light").color(secondaryColor));
        lore.add(Component.text("  ⚡ Judgment Day - Ultimate divine punishment").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ⚡ Divine Retribution - Stacks increase damage").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Lightning Dash, Divine Beam, Judgment Day").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Divine Retribution - Stacks increase damage").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Lightning Dash";
            case 1: return "Divine Beam";
            case 2: return "Judgment Day";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useLightningDash(player);
                break;
            case 1:
                useDivineBeam(player);
                break;
            case 2:
                useJudgmentDay(player);
                break;
        }
    }

    private void useLightningDash(Player player) {
        if (isOnCooldown(player, "Lightning Dash")) return;
        
        Location start = player.getLocation().clone();
        Vector direction = player.getEyeLocation().getDirection().normalize();
        
        // Smooth dash with velocity
        Vector dashVelocity = direction.multiply(2.5);
        dashVelocity.setY(0.3);
        player.setVelocity(dashVelocity);
        player.setFallDistance(0);
        
        playSound(player, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
        
        // Create smooth white dash trail using VFXShapes
        try {
            com.astralmajestica.vfx.VFXShapes vfxShapes = new com.astralmajestica.vfx.VFXShapes(plugin);
            vfxShapes.createDashTrail(player, org.bukkit.Color.fromRGB(255, 255, 255), 12);
        } catch (Exception e) {
            // Fallback to simple particles if VFXShapes fails
            for (int i = 0; i < 10; i++) {
                final int finalI = i;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    Location currentLoc = player.getLocation();
                    Location trailLoc = currentLoc.clone();
                    trailLoc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, trailLoc, 5);
                    trailLoc.getWorld().spawnParticle(Particle.DUST, trailLoc, 3, new Particle.DustOptions(Color.fromRGB(255, 255, 255), 1.0f));
                }, finalI * 2);
            }
        }
        
        // Damage enemies along the path
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Entity entity : player.getNearbyEntities(12, 12, 12)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector toEntity = entityLoc.toVector().subtract(start.toVector()).normalize();
                    double dot = direction.dot(toEntity);
                    
                    if (dot > 0.7 && entityLoc.distance(start) <= 12) {
                        dealDamage(entity, 20 + justiceStacks * 2);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 1, false, false));
                        }
                    }
                }
            }
        }, 5);
        
        playSound(player, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
        playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.2f);
        setCooldown(player, "Lightning Dash", 8000);
    }

    private void useDivineBeam(Player player) {
        if (isOnCooldown(player, "Divine Beam")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location endLoc = eyeLoc.clone().add(direction.multiply(30));
        
        // Charge-up
        playSound(player, Sound.ENTITY_EVOKER_PREPARE_SUMMON, 1.0f, 0.7f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Create divine beam
            for (double i = 0; i <= 30; i += 0.3) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.END_ROD, point, 15);
                point.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, point, 12);
                point.getWorld().spawnParticle(Particle.FIREWORK, point, 10);
            }
            
            // Damage in the beam path
            for (Entity entity : player.getNearbyEntities(30, 30, 30)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector beamDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = beamDir.dot(toEntity);
                    
                    if (dot > 0.85 && entityLoc.distance(eyeLoc) <= 30) {
                        dealDamage(entity, 35 + justiceStacks * 5);
                        
                        Vector knockback = direction.multiply(2);
                        knockback.setY(1);
                        entity.setVelocity(knockback);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 150, 2, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 150, 1, false, false));
                        }
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 0.8f);
            playSound(player, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
        }, 15);
        
        setCooldown(player, "Divine Beam", 20000);
    }

    private void useJudgmentDay(Player player) {
        if (isOnCooldown(player, "Judgment Day")) return;
        
        Location loc = player.getLocation();
        
        // Ultimate charge-up
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 0.8f);
        }, 30);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ELDER_GUARDIAN_CURSE, 1.0f, 0.7f);
        }, 50);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Massive lightning storm
            for (int i = 0; i < 30; i++) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    double angle = Math.random() * 2 * Math.PI;
                    double radius = Math.random() * 20;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    Location strikeLoc = new Location(loc.getWorld(), x, loc.getY(), z);
                    
                    strikeLoc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, strikeLoc, 1);
                    strikeLoc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, strikeLoc, 30);
                    strikeLoc.getWorld().spawnParticle(Particle.END_ROD, strikeLoc, 25);
                    
                    // Damage near lightning strikes
                    for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
                        if (entity != player && entity.getLocation().distance(strikeLoc) <= 5) {
                            dealDamage(entity, 25);
                            
                            if (entity instanceof Player) {
                                ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 2, false, false));
                            }
                        }
                    }
                }, i * 3);
            }
            
            // Final massive strike
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                for (int i = 0; i < 100; i++) {
                    double theta = Math.random() * 2 * Math.PI;
                    double phi = Math.random() * Math.PI;
                    double r = Math.random() * 25;
                    double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                    double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                    double z = loc.getZ() + r * Math.cos(phi);
                    Location particleLoc = new Location(loc.getWorld(), x, y, z);
                    
                    loc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, particleLoc, 20);
                    loc.getWorld().spawnParticle(Particle.END_ROD, particleLoc, 15);
                    loc.getWorld().spawnParticle(Particle.FIREWORK, particleLoc, 12);
                }
                
                // Devastating damage
                for (Entity entity : player.getNearbyEntities(25, 25, 25)) {
                    if (entity != player) {
                        dealDamage(entity, 60 + justiceStacks * 10);
                        
                        Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(4);
                        knockback.setY(2.5);
                        entity.setVelocity(knockback);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 250, 4, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 250, 3, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 150, 0, false, false));
                        }
                    }
                }
                
                // Reset justice stacks
                justiceStacks = 0;
                
                playSound(player, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 2.0f, 0.5f);
                playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.6f);
            }, 90);
        }, 60);
        
        setCooldown(player, "Judgment Day", 75000);
    }

    public void onHit(Player player, Entity target) {
        // Gain justice stacks on hit
        if (justiceStacks < 10) {
            justiceStacks++;
        }
        
        // Bonus damage based on stacks
        double bonusDamage = justiceStacks * 2;
        dealDamage(target, bonusDamage);
        
        // Mark target with glowing
        if (target instanceof Player) {
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 60, 0, false, false));
        }
    }

    public void applyPassive(Player player) {
        // Passive effect - constant regeneration and speed
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 200, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, 0, false, false));
    }

    @Override
    public void applyPassive(Player player, boolean holdingWeapon) {
        int duration = holdingWeapon ? 180 : 140;
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, duration, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, duration, 0, false, false));
    }
}

