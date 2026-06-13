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

public class DivineAxeRhitta extends AstralWeapon {

    private int solarStacks = 0;

    public DivineAxeRhitta(AstralMajestica plugin) {
        super(plugin, "Divine Axe Rhitta", Material.MACE, "☀️", 
              TextColor.color(255, 165, 0), TextColor.color(255, 69, 0), 
              Color.fromRGB(255, 165, 0));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ☀️ Miniature Sun - Create burning sun").color(secondaryColor));
        lore.add(Component.text("  ☀️ Sun God's Judgment - Pillar of sunlight").color(secondaryColor));
        lore.add(Component.text("  ☀️ Solar Cataclysm - Ultimate destruction").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ☀️ Rising Heat - Hits grant Solar Stacks").color(secondaryColor));
        lore.add(Component.text("  ☀️ Solar Power - Strength during daytime").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Miniature Sun, Sun God's Judgment, Solar Cataclysm").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Rising Heat, Solar Power").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Miniature Sun";
            case 1: return "Sun God's Judgment";
            case 2: return "Solar Cataclysm";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useMiniatureSun(player);
                break;
            case 1:
                useSunGodsJudgment(player);
                break;
            case 2:
                useSolarCataclysm(player);
                break;
        }
    }

    private void useMiniatureSun(Player player) {
        if (isOnCooldown(player, "Miniature Sun")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location target = eyeLoc.clone().add(direction.multiply(12));
        
        playSound(player, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            for (int i = 0; i < 40; i++) {
                final int finalI = i;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    for (int j = 0; j < 15; j++) {
                        double theta = Math.random() * 2 * Math.PI;
                        double phi = Math.random() * Math.PI;
                        double r = 2 + Math.random() * 2;
                        double x = target.getX() + r * Math.sin(phi) * Math.cos(theta);
                        double y = target.getY() + r * Math.sin(phi) * Math.sin(theta);
                        double z = target.getZ() + r * Math.cos(phi);
                        Location particleLoc = new Location(target.getWorld(), x, y, z);
                        
                        target.getWorld().spawnParticle(Particle.FLAME, particleLoc, 12);
                        target.getWorld().spawnParticle(Particle.LAVA, particleLoc, 8);
                    }
                    
                    for (Entity entity : player.getNearbyEntities(15, 15, 15)) {
                        if (entity != player && entity.getLocation().distance(target) <= 6) {
                            dealDamage(entity, 5);
                            entity.setFireTicks(30);
                        }
                    }
                }, finalI * 3);
            }
            
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                for (int i = 0; i < 30; i++) {
                    double theta = Math.random() * 2 * Math.PI;
                    double phi = Math.random() * Math.PI;
                    double r = Math.random() * 8;
                    double x = target.getX() + r * Math.sin(phi) * Math.cos(theta);
                    double y = target.getY() + r * Math.sin(phi) * Math.sin(theta);
                    double z = target.getZ() + r * Math.cos(phi);
                    Location particleLoc = new Location(target.getWorld(), x, y, z);
                    
                    target.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 8);
                    target.getWorld().spawnParticle(Particle.FLAME, particleLoc, 15);
                }
                
                for (Entity entity : player.getNearbyEntities(15, 15, 15)) {
                    if (entity != player && entity.getLocation().distance(target) <= 8) {
                        dealDamage(entity, 30);
                        entity.setFireTicks(80);
                        
                        Vector knockback = entity.getLocation().toVector().subtract(target.toVector()).normalize().multiply(1.25);
                        knockback.setY(0.5);
                        entity.setVelocity(knockback);
                    }
                }
                
                playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.4f);
            }, 120);
        }, 15);
        
        setCooldown(player, "Miniature Sun", 25000);
    }

    private void useSunGodsJudgment(Player player) {
        if (isOnCooldown(player, "Sun God's Judgment")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        // Charge-up
        playSound(player, Sound.ENTITY_EVOKER_PREPARE_SUMMON, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location endLoc = eyeLoc.clone().add(direction.multiply(25));
            
            // Create pillar of sunlight
            for (double i = 0; i <= 25; i += 0.5) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.FLAME, point, 20);
                point.getWorld().spawnParticle(Particle.LAVA, point, 15);
                point.getWorld().spawnParticle(Particle.SMOKE, point, 10);
            }
            
            // Damage in the path
            for (Entity entity : player.getNearbyEntities(25, 25, 25)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector beamDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = beamDir.dot(toEntity);
                    
                    if (dot > 0.8 && entityLoc.distance(eyeLoc) <= 25) {
                        dealDamage(entity, 28);
                        entity.setFireTicks(120);
                        
                        Vector knockback = direction.multiply(1.25);
                        knockback.setY(0.5);
                        entity.setVelocity(knockback);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 2, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 3, false, false));
                        }
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.5f, 0.5f);
        }, 25);
        
        setCooldown(player, "Sun God's Judgment", 25000);
    }

    private void useSolarCataclysm(Player player) {
        if (isOnCooldown(player, "Solar Cataclysm")) return;
        
        Location loc = player.getLocation();
        long time = player.getWorld().getTime();
        boolean isNoon = time >= 5800 && time <= 6200;
        
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_BLAZE_BURN, 1.0f, 0.7f);
        }, 20);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.6f);
        }, 40);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Escanor's "The One" transformation effect
            double powerMultiplier = isNoon ? 1.5 : 1.0;
            int particleCount = (int)(150 * powerMultiplier);
            double explosionRadius = 25 * powerMultiplier;
            
            for (int i = 0; i < particleCount; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * explosionRadius;
                double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = loc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(loc.getWorld(), x, y, z);
                
                loc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 20);
                loc.getWorld().spawnParticle(Particle.LAVA, particleLoc, 15);
                loc.getWorld().spawnParticle(Particle.SMOKE, particleLoc, 10);
                loc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 8);
            }
            
            // Escanor's devastating power
            for (Entity entity : player.getNearbyEntities(explosionRadius, explosionRadius, explosionRadius)) {
                if (entity != player) {
                    double damage = 42 * powerMultiplier;
                    dealDamage(entity, damage);
                    entity.setFireTicks(180);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(2);
                    knockback.setY(1.25);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 250, 2, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 250, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 150, 0, false, false));
                    }
                }
            }
            
            // Escanor's power boost for player
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 400, isNoon ? 5 : 3, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 400, 2, false, false));
            player.setHealth(Math.min(player.getHealth() + 10, player.getMaxHealth()));
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 2.5f, 0.3f);
            playSound(player, Sound.ENTITY_ENDER_DRAGON_DEATH, 1.0f, 0.5f);
        }, 60);
        
        setCooldown(player, "Solar Cataclysm", 75000);
    }

    private Player getNearestPlayer(Player player) {
        Player nearest = null;
        double nearestDist = 20;
        
        for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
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
        solarStacks = Math.min(solarStacks + 1, 10);
        
        double bonusDamage = solarStacks * 0.5;
        dealDamage(target, bonusDamage);
        
        // Hit indication - glowing effect
        if (target instanceof Player) {
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 60, 0, false, false));
        }
    }

    public void applyPassive(Player player) {
        long time = player.getWorld().getTime();
        boolean isDay = time >= 0 && time < 12000;
        
        if (isDay) {
            double noon = 6000;
            double distanceFromNoon = Math.abs(time - noon);
            double strengthLevel = Math.max(0, 3 - (distanceFromNoon / 3000));
            
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, (int) strengthLevel, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200, 0, false, false));
        }
    }

    @Override
    public void applyPassive(Player player, boolean holdingWeapon) {
        long time = player.getWorld().getTime();
        boolean isDay = time >= 0 && time < 12000;
        
        if (isDay) {
            int duration = holdingWeapon ? 180 : 140;
            double noon = 6000;
            double distanceFromNoon = Math.abs(time - noon);
            double strengthLevel = Math.max(0, 3 - (distanceFromNoon / 3000));
            
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, duration, (int) strengthLevel, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, duration, 0, false, false));
        }
    }
}

