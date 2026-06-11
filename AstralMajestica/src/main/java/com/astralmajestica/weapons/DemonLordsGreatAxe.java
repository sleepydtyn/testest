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
        lore.add(Component.text("  👹 Abyssal Slash - Cleave through dimensions").color(secondaryColor));
        lore.add(Component.text("  👹 Demon's Fury - Unleash stored power").color(secondaryColor));
        lore.add(Component.text("  👹 Hellfire Cataclysm - Ultimate inferno").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  👹 Cursed Strikes - Hits apply wither and slowness").color(secondaryColor));
        lore.add(Component.text("  👹 Demon Power - Stacks increase ability power").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Abyssal Slash, Demon's Fury, Hellfire Cataclysm").color(primaryColor);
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
            case 0: return "Abyssal Slash";
            case 1: return "Demon's Fury";
            case 2: return "Hellfire Cataclysm";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useAbyssalSlash(player);
                break;
            case 1:
                useDemonsFury(player);
                break;
            case 2:
                useHellfireCataclysm(player);
                break;
        }
    }

    private void useAbyssalSlash(Player player) {
        if (isOnCooldown(player, "Abyssal Slash")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location endLoc = eyeLoc.clone().add(direction.multiply(14));
            
            for (double i = 0; i <= 14; i += 0.2) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, point, 12);
                point.getWorld().spawnParticle(Particle.SQUID_INK, point, 10);
                point.getWorld().spawnParticle(Particle.SMOKE, point, 8);
            }
            
            for (Entity entity : player.getNearbyEntities(14, 14, 14)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector slashDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = slashDir.dot(toEntity);
                    
                    if (dot > 0.8 && entityLoc.distance(eyeLoc) <= 14) {
                        double damage = 32 + demonPower * 3;
                        dealDamage(entity, damage);
                        
                        Vector knockback = direction.multiply(2.5);
                        knockback.setY(1);
                        entity.setVelocity(knockback);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 180, 1 + demonPower, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 180, 2, false, false));
                        }
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.7f);
        }, 8);
        
        setCooldown(player, "Abyssal Slash", 18000);
    }

    private void useDemonsFury(Player player) {
        if (isOnCooldown(player, "Demon's Fury")) return;
        
        if (demonPower == 0) {
            player.sendMessage("§cNo demon power stacks to unleash!");
            return;
        }
        
        Location loc = player.getLocation();
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        for (int i = 0; i < 40; i++) {
            final int finalI = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double radius = 4 + finalI * 0.4;
                for (int j = 0; j < 12; j++) {
                    double angle = (j / 12.0) * 2 * Math.PI;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + 1 + Math.random() * 2, z);
                    particleLoc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 10);
                    particleLoc.getWorld().spawnParticle(Particle.SQUID_INK, particleLoc, 8);
                    particleLoc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 6);
                }
            }, finalI * 2);
        }
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (Entity entity : player.getNearbyEntities(18, 18, 18)) {
                if (entity != player) {
                    double damage = 40 + demonPower * 5;
                    dealDamage(entity, damage);
                    entity.setFireTicks(120);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(3);
                    knockback.setY(2);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 200, 2 + demonPower, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 3, false, false));
                    }
                }
            }
            
            demonPower = 0;
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.5f);
            playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.6f);
        }, 80);
        
        setCooldown(player, "Demon's Fury", 35000);
    }

    private void useHellfireCataclysm(Player player) {
        if (isOnCooldown(player, "Hellfire Cataclysm")) return;
        
        Location loc = player.getLocation();
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.7f);
        }, 20);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.6f);
        }, 40);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (int i = 0; i < 180; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * 28;
                double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = loc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(loc.getWorld(), x, y, z);
                
                loc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 25);
                loc.getWorld().spawnParticle(Particle.LAVA, particleLoc, 20);
                loc.getWorld().spawnParticle(Particle.SMOKE, particleLoc, 15);
                loc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 12);
                loc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 10);
            }
            
            for (Entity entity : player.getNearbyEntities(28, 28, 28)) {
                if (entity != player) {
                    double damage = 65 + demonPower * 8;
                    dealDamage(entity, damage);
                    entity.setFireTicks(220);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(4.5);
                    knockback.setY(2.5);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 280, 4, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 280, 5, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 200, 0, false, false));
                    }
                }
            }
            
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 400, 3, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 400, 2, false, false));
            player.setHealth(Math.min(player.getHealth() + 10, player.getMaxHealth()));
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 2.5f, 0.3f);
            playSound(player, Sound.ENTITY_ENDER_DRAGON_DEATH, 1.0f, 0.5f);
        }, 60);
        
        setCooldown(player, "Hellfire Cataclysm", 70000);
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
                hitLoc.getWorld().spawnParticle(Particle.SMOKE, particleLoc, 10);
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

    @Override
    public void applyPassive(Player player, boolean holdingWeapon) {
        int duration = holdingWeapon ? 180 : 140;
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, duration, demonPower, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, duration, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, duration, 0, false, false));
    }
}



