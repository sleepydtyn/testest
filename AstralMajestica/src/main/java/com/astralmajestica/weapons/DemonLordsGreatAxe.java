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

public class DemonLordsGreatAxe extends AstralWeapon {

    private boolean nextHitCreatesCrater = false;
    private int demonPower = 0;

    public DemonLordsGreatAxe(AstralMajestica plugin) {
        super(plugin, "Demon Lord's Great Axe", Material.MACE, "👹", 
              TextColor.color(128, 0, 128), TextColor.color(75, 0, 130), 
              Color.fromRGB(128, 0, 128));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  👹 Demonic Roar - Terrify and weaken enemies").color(secondaryColor));
        lore.add(Component.text("  👹 Crater Strike - Devastating ground smash").color(secondaryColor));
        lore.add(Component.text("  👹 Hellfire Inferno - Ultimate demonic destruction").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  👹 Cursed Strikes - Hits apply wither and slowness").color(secondaryColor));
        lore.add(Component.text("  👹 Demon Power - Stacks increase ability power").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Demonic Roar, Crater Strike, Hellfire Inferno").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Cursed Strikes, Demon Power").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Demonic Roar";
            case 1: return "Crater Strike";
            case 2: return "Hellfire Inferno";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useDemonicRoar(player);
                break;
            case 1:
                useCraterStrike(player);
                break;
            case 2:
                useHellfireInferno(player);
                break;
        }
    }

    private void useDemonicRoar(Player player) {
        if (isOnCooldown(player, "Demonic Roar")) return;
        
        Location center = player.getLocation();
        
        // Create demonic roar visual
        for (int i = 0; i < 30; i++) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double angle = Math.random() * 2 * Math.PI;
                double radius = 5 + Math.random() * 5;
                double x = center.getX() + radius * Math.cos(angle);
                double z = center.getZ() + radius * Math.sin(angle);
                Location particleLoc = new Location(center.getWorld(), x, center.getY() + Math.random() * 3, z);
                
                center.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 10);
                center.getWorld().spawnParticle(Particle.SQUID_INK, particleLoc, 8);
                center.getWorld().spawnParticle(Particle.SMOKE_LARGE, particleLoc, 6);
            }, i * 3);
        }
        
        // Weaken nearby enemies
        for (Entity entity : player.getNearbyEntities(15, 15, 15)) {
            if (entity != player && entity instanceof Player) {
                Player target = (Player) entity;
                int amplifier = 1 + demonPower;
                target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 300, amplifier, false, false));
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 300, amplifier, false, false));
                target.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 200, 0, false, false));
            }
        }
        
        playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.5f);
        playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.6f);
        setCooldown(player, "Demonic Roar", 20000);
    }

    private void useCraterStrike(Player player) {
        if (isOnCooldown(player, "Crater Strike")) return;
        
        nextHitCreatesCrater = true;
        
        // Charge-up visual
        Location loc = player.getLocation();
        for (int i = 0; i < 20; i++) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double angle = Math.random() * 2 * Math.PI;
                double radius = 1 + Math.random() * 2;
                double x = loc.getX() + radius * Math.cos(angle);
                double z = loc.getZ() + radius * Math.sin(angle);
                Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + Math.random(), z);
                
                loc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 8);
                loc.getWorld().spawnParticle(Particle.LAVA, particleLoc, 6);
                loc.getWorld().spawnParticle(Particle.SMOKE_LARGE, particleLoc, 5);
            }, i * 2);
        }
        
        playSound(player, Sound.ENTITY_WOLF_GROWL, 1.0f, 0.5f);
        playSound(player, Sound.ENTITY_WITHER_BREAK_BLOCK, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            nextHitCreatesCrater = false;
        }, 200);
        
        setCooldown(player, "Crater Strike", 25000);
    }

    private void useHellfireInferno(Player player) {
        if (isOnCooldown(player, "Hellfire Inferno")) return;
        
        Location loc = player.getLocation();
        
        // Ultimate charge-up
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.7f);
        }, 30);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.6f);
        }, 50);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Massive hellfire explosion
            for (int i = 0; i < 200; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * 30;
                double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = loc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(loc.getWorld(), x, y, z);
                
                loc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 25);
                loc.getWorld().spawnParticle(Particle.LAVA, particleLoc, 20);
                loc.getWorld().spawnParticle(Particle.SMOKE_LARGE, particleLoc, 15);
                loc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 12);
                loc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 10);
            }
            
            // Devastating damage
            for (Entity entity : player.getNearbyEntities(30, 30, 30)) {
                if (entity != player) {
                    double damage = 60 + demonPower * 8;
                    dealDamage(entity, damage);
                    entity.setFireTicks(250);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(5);
                    knockback.setY(3);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        int amplifier = 3 + demonPower;
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 350, 2, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 350, amplifier, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 350, amplifier, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 200, 0, false, false));
                    }
                }
            }
            
            // Reset demon power
            demonPower = 0;
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 3.0f, 0.2f);
            playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.5f);
        }, 70);
        
        setCooldown(player, "Hellfire Inferno", 90000);
    }

    public void onHit(Player player, Entity target) {
        // Gain demon power on hit
        if (demonPower < 10) {
            demonPower++;
        }
        
        // Cursed strikes passive
        if (target instanceof Player) {
            int amplifier = demonPower;
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 80, 0, false, false));
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, amplifier, false, false));
        }
        
        // Mark target with glowing
        if (target instanceof Player) {
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 60, 0, false, false));
        }
        
        if (nextHitCreatesCrater) {
            Location hitLoc = target.getLocation();
            
            // Create crater visual
            for (int i = 0; i < 50; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * 8;
                double x = hitLoc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = hitLoc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = hitLoc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(hitLoc.getWorld(), x, y, z);
                
                hitLoc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 15);
                hitLoc.getWorld().spawnParticle(Particle.LAVA, particleLoc, 12);
                hitLoc.getWorld().spawnParticle(Particle.SMOKE_LARGE, particleLoc, 10);
                hitLoc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 8);
            }
            
            // Damage nearby entities
            for (Entity entity : player.getNearbyEntities(8, 8, 8)) {
                if (entity != player) {
                    double damage = 35 + demonPower * 5;
                    dealDamage(entity, damage);
                    entity.setFireTicks(150);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(hitLoc.toVector()).normalize().multiply(3);
                    knockback.setY(2);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 2, false, false));
                    }
                }
            }
            
            nextHitCreatesCrater = false;
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.5f);
            playSound(player, Sound.ENTITY_WITHER_BREAK_BLOCK, 1.0f, 0.7f);
        }
    }

    public void applyPassive(Player player) {
        // Passive buffs
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, demonPower, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 200, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200, 0, false, false));
    }
}


