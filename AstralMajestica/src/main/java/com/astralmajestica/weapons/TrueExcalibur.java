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

    private int floatingSwordIndex = 0;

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
        lore.add(Component.text("  ⚔ Gate of Babylon - Fire floating swords").color(secondaryColor));
        lore.add(Component.text("  ⚔ Golden Beam - Massive piercing beam").color(secondaryColor));
        lore.add(Component.text("  ⚔ Ultimate Beam - Omnidirectional destruction").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ⚔ Excalibur's Will - Infinite Strength II").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Gate of Babylon, Golden Beam, Ultimate Beam").color(primaryColor);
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
            case 0: return "Gate of Babylon";
            case 1: return "Golden Beam";
            case 2: return "Ultimate Beam";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useGateOfBabylon(player);
                break;
            case 1:
                useGoldenBeam(player);
                break;
            case 2:
                useUltimateBeam(player);
                break;
        }
    }

    private void useGateOfBabylon(Player player) {
        if (isOnCooldown(player, "Gate of Babylon")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        playSound(player, Sound.ENTITY_ITEM_BREAK, 1.0f, 0.8f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (int i = 0; i < 5; i++) {
                final int finalI = i;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    Location swordLoc = eyeLoc.clone().add(direction.multiply(2 + finalI * 2));
                    getVFX().trueExcaliburFloatingSword(swordLoc, finalI, 5);
                    
                    Location targetLoc = swordLoc.clone().add(direction.multiply(20));
                    getVFX().trueExcaliburBeam(swordLoc, targetLoc);
                    
                    for (Entity entity : player.getNearbyEntities(25, 25, 25)) {
                        if (entity != player && entity.getLocation().distance(swordLoc) <= 20) {
                            Vector toEntity = entity.getLocation().toVector().subtract(swordLoc.toVector()).normalize();
                            double dot = direction.dot(toEntity);
                            if (dot > 0.7) {
                                dealDamage(entity, 12);
                            }
                        }
                    }
                    
                    playSound(player, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 0.6f, 1.0f);
                }, i * 4);
            }
        }, 5);
        
        setCooldown(player, "Gate of Babylon", 5000);
    }

    private void useGoldenBeam(Player player) {
        if (isOnCooldown(player, "Golden Beam")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location endLoc = eyeLoc.clone().add(direction.multiply(40));
        
        // Cinematic charge-up
        playSound(player, Sound.ENTITY_EVOKER_PREPARE_SUMMON, 1.0f, 0.8f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Fire the beam with dramatic effect
            getVFX().trueExcaliburBeam(eyeLoc, endLoc);
            
            for (Entity entity : player.getNearbyEntities(40, 40, 40)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector beamDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = beamDir.dot(toEntity);
                    
                    if (dot > 0.85 && entityLoc.distance(eyeLoc) <= 40) {
                        dealDamage(entity, 20);
                        entity.setFireTicks(60);
                        // Knockback effect
                        Vector knockback = direction.multiply(2);
                        entity.setVelocity(knockback);
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 0.5f);
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.0f);
        }, 20);
        
        setCooldown(player, "Golden Beam", 8000);
    }

    private void useUltimateBeam(Player player) {
        if (isOnCooldown(player, "Ultimate Beam")) return;
        
        Location center = player.getLocation();
        
        // Dramatic charge-up sequence
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.8f);
        }, 20);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.6f);
            
            // Omnidirectional beam explosion
            getVFX().trueExcaliburUltimateBeam(center);
            
            for (Entity entity : player.getNearbyEntities(40, 40, 40)) {
                if (entity != player) {
                    dealDamage(entity, 35);
                    // Massive knockback
                    Vector knockback = entity.getLocation().toVector().subtract(center.toVector()).normalize().multiply(3);
                    knockback.setY(1.5);
                    entity.setVelocity(knockback);
                    entity.setFireTicks(100);
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.3f);
        }, 40);
        
        setCooldown(player, "Ultimate Beam", 45000);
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
