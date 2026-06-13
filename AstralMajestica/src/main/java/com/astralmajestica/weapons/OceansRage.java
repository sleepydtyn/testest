package com.astralmajestica.weapons;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.vfx.VFXSpawner;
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
        super(plugin, "Ocean's Rage", Material.TRIDENT, "🌊", 
              TextColor.color(0, 191, 255), TextColor.color(0, 100, 200), 
              Color.fromRGB(0, 191, 255));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌊 Trident Throw - Launch trident with force").color(secondaryColor));
        lore.add(Component.text("  🌊 Tsunami Surge - Devastating wave").color(secondaryColor));
        lore.add(Component.text("  🌊 Poseidon's Fury - Ocean's wrath").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌊 Ocean's Grace - Aquatic mastery").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Trident Throw, Tsunami Surge, Poseidon's Fury").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Ocean's Grace - Water mobility").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Trident Throw";
            case 1: return "Tsunami Surge";
            case 2: return "Poseidon's Fury";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useTridentThrow(player);
                break;
            case 1:
                useTsunamiSurge(player);
                break;
            case 2:
                usePoseidonsFury(player);
                break;
        }
    }

    private void useTridentThrow(Player player) {
        if (isOnCooldown(player, "Trident Throw")) return;
        
        // Record ability use for performance tracking
        recordAbilityUse(player, 0);
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        playSound(player, Sound.ENTITY_DROWNED_SHOOT, 1.0f, 0.8f);
        
        // Spawn data-driven VFX for trident throw
        VFXSpawner vfxSpawner = plugin.getVFXSpawner();
        vfxSpawner.spawnWeaponVFX("OceansRage", "ability_0", eyeLoc);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location endLoc = eyeLoc.clone().add(direction.multiply(20));
            
            for (double i = 0; i <= 20; i += 0.3) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.BUBBLE, point, 5);
                point.getWorld().spawnParticle(Particle.BUBBLE_COLUMN_UP, point, 3);
            }
            
            for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector throwDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = throwDir.dot(toEntity);
                    
                    if (dot > 0.7 && entityLoc.distance(eyeLoc) <= 20) {
                        dealDamage(entity, 30);
                        Vector knockback = entity.getLocation().toVector().subtract(eyeLoc.toVector()).normalize().multiply(1);
                        knockback.setY(0.5);
                        entity.setVelocity(knockback);
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_DOLPHIN_PLAY, 1.0f, 1.0f);
        }, 5);
        
        setCooldown(player, "Trident Throw", 12000);
    }

    private void useTsunamiSurge(Player player) {
        if (isOnCooldown(player, "Tsunami Surge")) return;
        
        // Record ability use for performance tracking
        recordAbilityUse(player, 1);
        
        Location loc = player.getLocation();
        playSound(player, Sound.ENTITY_PLAYER_SPLASH, 1.0f, 0.7f);
        
        // Spawn data-driven VFX for tsunami surge
        VFXSpawner vfxSpawner = plugin.getVFXSpawner();
        vfxSpawner.spawnWeaponVFX("OceansRage", "ability_1", loc);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Entity entity : player.getNearbyEntities(15, 15, 15)) {
                if (entity != player) {
                    dealDamage(entity, 25);
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(1.5);
                    knockback.setY(1);
                    entity.setVelocity(knockback);
                }
            }
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.6f);
        }, 60);
        
        setCooldown(player, "Tsunami Surge", 20000);
    }

    private void usePoseidonsFury(Player player) {
        if (isOnCooldown(player, "Poseidon's Fury")) return;
        
        // Record ability use for performance tracking
        recordAbilityUse(player, 2);
        
        Location loc = player.getLocation();
        playSound(player, Sound.ENTITY_ELDER_GUARDIAN_CURSE, 1.0f, 0.5f);
        
        // Spawn data-driven VFX for poseidon's fury
        VFXSpawner vfxSpawner = plugin.getVFXSpawner();
        vfxSpawner.spawnWeaponVFX("OceansRage", "ability_2", loc);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Entity entity : player.getNearbyEntities(25, 25, 25)) {
                if (entity != player) {
                    dealDamage(entity, 45);
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(2);
                    knockback.setY(1.5);
                    entity.setVelocity(knockback);
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 3, false, false));
                    }
                }
            }
            playSound(player, Sound.ENTITY_ELDER_GUARDIAN_DEATH, 1.5f, 0.6f);
        }, 120);
        
        setCooldown(player, "Poseidon's Fury", 45000);
    }

    public void applyPassive(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, Integer.MAX_VALUE, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, Integer.MAX_VALUE, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.CONDUIT_POWER, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    public void applyPassive(Player player, boolean holdingWeapon) {
        int duration = holdingWeapon ? 180 : 140;
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, duration, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, duration, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, duration, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.CONDUIT_POWER, duration, 0, false, false));
    }
}
