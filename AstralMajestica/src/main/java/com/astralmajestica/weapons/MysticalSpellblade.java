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

public class MysticalSpellblade extends AstralWeapon {

    private boolean empowered = false;
    private int markHits = 0;
    private Player markedTarget = null;

    public MysticalSpellblade(AstralMajestica plugin) {
        super(plugin, "Mystical Spellblade", Material.NETHERITE_SWORD, "✨", 
              TextColor.color(255, 105, 180), TextColor.color(128, 0, 128), 
              Color.fromRGB(255, 105, 180));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ✨ Arcane Shield - Gain 8 absorption hearts").color(secondaryColor));
        lore.add(Component.text("  ✨ Mystic Empowerment - Boost damage & magic bolts").color(secondaryColor));
        lore.add(Component.text("  ✨ Arcane Storm - Unleash magical devastation").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ✨ Arcane Mastery - Magic damage bonus").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Arcane Shield, Mystic Empowerment, Arcane Storm").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Arcane Mastery - Magic damage bonus").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Arcane Shield";
            case 1: return "Mystic Empowerment";
            case 2: return "Arcane Storm";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useArcaneShield(player);
                break;
            case 1:
                useMysticEmpowerment(player);
                break;
            case 2:
                useArcaneStorm(player);
                break;
        }
    }

    private void useArcaneShield(Player player) {
        if (isOnCooldown(player, "Arcane Shield")) return;
        
        Location loc = player.getLocation();
        
        // Create shield visual effect
        for (int i = 0; i < 30; i++) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double angle = Math.random() * 2 * Math.PI;
                double radius = 2 + Math.random() * 1;
                double x = loc.getX() + radius * Math.cos(angle);
                double z = loc.getZ() + radius * Math.sin(angle);
                Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + 1 + Math.random(), z);
                
                loc.getWorld().spawnParticle(Particle.ENCHANT, particleLoc, 10);
                loc.getWorld().spawnParticle(Particle.PORTAL, particleLoc, 8);
            }, i * 2);
        }
        
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 400, 3, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 400, 0, false, false));
        
        playSound(player, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        playSound(player, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 0.8f);
        setCooldown(player, "Arcane Shield", 15000);
    }

    private void useMysticEmpowerment(Player player) {
        if (isOnCooldown(player, "Mystic Empowerment")) return;
        
        empowered = true;
        Location loc = player.getLocation();
        
        // Create empowerment visual effect
        for (int i = 0; i < 40; i++) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double angle = Math.random() * 2 * Math.PI;
                double radius = 1 + Math.random() * 2;
                double x = loc.getX() + radius * Math.cos(angle);
                double z = loc.getZ() + radius * Math.sin(angle);
                Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + Math.random() * 2, z);
                
                loc.getWorld().spawnParticle(Particle.ENCHANT, particleLoc, 12);
                loc.getWorld().spawnParticle(Particle.ENCHANT, particleLoc, 10);
            }, i * 3);
        }
        
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 300, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 300, 1, false, false));
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            empowered = false;
        }, 300);
        
        playSound(player, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 1.0f);
        playSound(player, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 0.8f);
        setCooldown(player, "Mystic Empowerment", 45000);
    }

    private void useArcaneStorm(Player player) {
        if (isOnCooldown(player, "Arcane Storm")) return;
        
        Location loc = player.getLocation();
        playSound(player, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 0.6f);
        
        for (int i = 0; i < 40; i++) {
            final int finalI = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double radius = 3 + finalI * 0.5;
                for (int j = 0; j < 12; j++) {
                    double angle = (j / 12.0) * 2 * Math.PI;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + 1 + Math.random() * 3, z);
                    particleLoc.getWorld().spawnParticle(Particle.ENCHANT, particleLoc, 10);
                    particleLoc.getWorld().spawnParticle(Particle.PORTAL, particleLoc, 5);
                }
            }, finalI * 2);
        }
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Entity entity : player.getNearbyEntities(18, 18, 18)) {
                if (entity != player) {
                    dealDamage(entity, 35);
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 150, 2, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 150, 1, false, false));
                    }
                }
            }
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.6f);
        }, 80);
        
        setCooldown(player, "Arcane Storm", 30000);
    }

    private Player getNearestPlayer(Player player) {
        Player nearest = null;
        double nearestDist = 15;
        
        for (Entity entity : player.getNearbyEntities(15, 15, 15)) {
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
        if (empowered) {
            Location eyeLoc = player.getEyeLocation();
            Location targetLoc = target.getLocation();
            
            // Create magic bolt visual
            for (double i = 0; i <= 1; i += 0.1) {
                Location point = eyeLoc.clone().add(targetLoc.toVector().subtract(eyeLoc.toVector()).multiply(i));
                point.getWorld().spawnParticle(Particle.ENCHANT, point, 5);
                point.getWorld().spawnParticle(Particle.ENCHANT, point, 3);
            }
            
            dealDamage(target, 5);
        }
        
        if (markedTarget == target) {
            markHits++;
            // Visual feedback for mark hit
            target.getWorld().spawnParticle(Particle.ENCHANT, target.getLocation(), 10);
        }
        
        // Passive - bonus magic damage
        dealDamage(target, 3);
    }

    protected void markPlayer(Player target) {
        if (target instanceof Player) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, false));
        }
    }

    public void applyPassive(Player player) {
        // Passive effect - constant mana regeneration simulation
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 200, 0, false, false));
    }

    @Override
    public void applyPassive(Player player, boolean holdingWeapon) {
        int duration = holdingWeapon ? 180 : 140;
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, duration, 0, false, false));
    }
}



