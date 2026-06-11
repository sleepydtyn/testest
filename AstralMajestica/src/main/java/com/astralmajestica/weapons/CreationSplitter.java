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

public class CreationSplitter extends AstralWeapon {

    private double storedDamage = 0;
    private int soulCount = 0;

    public CreationSplitter(AstralMajestica plugin) {
        super(plugin, "Creation Splitter", Material.NETHERITE_SWORD, "💀", 
              TextColor.color(128, 0, 128), TextColor.color(50, 0, 50), 
              Color.fromRGB(128, 0, 128));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  💀 Soul Bind - Link your fate with target").color(secondaryColor));
        lore.add(Component.text("  💀 Void Step - Teleport through dimensions").color(secondaryColor));
        lore.add(Component.text("  💀 Soul Requiem - Unleash collected souls").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  💀 Soul Collector - Gain power from each kill").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Soul Bind, Void Step, Soul Requiem").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Soul Collector - Store damage from kills").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Soul Bind";
            case 1: return "Void Step";
            case 2: return "Soul Requiem";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useSoulBind(player);
                break;
            case 1:
                useVoidStep(player);
                break;
            case 2:
                useSoulRequiem(player);
                break;
        }
    }

    private void useSoulBind(Player player) {
        if (isOnCooldown(player, "Soul Bind")) return;
        
        Location loc = player.getLocation();
        Player target = null;
        
        // Find nearest enemy player
        for (Entity entity : player.getNearbyEntities(15, 15, 15)) {
            if (entity instanceof Player && entity != player) {
                target = (Player) entity;
                break;
            }
        }
        
        if (target == null) {
            player.sendMessage("§cNo target in range!");
            return;
        }
        
        playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.5f);
        
        final Player finalTarget = target;
        final Player finalPlayer = player;
        
        // Soul link visual effect
        for (int i = 0; i < 30; i++) {
            final int finalI = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                Location start = finalPlayer.getLocation().add(0, 1, 0);
                Location end = finalTarget.getLocation().add(0, 1, 0);
                Vector dir = end.toVector().subtract(start.toVector()).normalize();
                
                for (double j = 0; j <= 1; j += 0.1) {
                    Location point = start.clone().add(dir.clone().multiply(start.distance(end) * j));
                    point.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, point, 3);
                    point.getWorld().spawnParticle(Particle.PORTAL, point, 2);
                }
            }, i * 2);
        }
        
        // Apply soul bind effect - share damage for 10 seconds
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            soulCount++;
            storedDamage += 10;
            
            // Both players take shared damage
            dealDamage(finalTarget, 20);
            finalPlayer.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 100, 0, false, false));
            finalTarget.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 100, 1, false, false));
            finalTarget.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 2, false, false));
            
            playSound(finalPlayer, Sound.ENTITY_WITHER_HURT, 1.0f, 0.7f);
        }, 60);
        
        setCooldown(player, "Soul Bind", 25000);
    }

    private void useVoidStep(Player player) {
        if (isOnCooldown(player, "Void Step")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.8f);
        
        // Create void portal at current location
        Location currentLoc = player.getLocation();
        for (int i = 0; i < 20; i++) {
            final int finalI = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double angle = Math.random() * 2 * Math.PI;
                double radius = 2;
                double x = currentLoc.getX() + radius * Math.cos(angle);
                double z = currentLoc.getZ() + radius * Math.sin(angle);
                Location particleLoc = new Location(currentLoc.getWorld(), x, currentLoc.getY() + 1, z);
                
                particleLoc.getWorld().spawnParticle(Particle.PORTAL, particleLoc, 5);
                particleLoc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 3);
            }, finalI * 2);
        }
        
        // Teleport forward
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location teleportLoc = eyeLoc.clone().add(direction.multiply(12));
            player.teleport(teleportLoc);
            
            // Create void trail
            for (double i = 0; i <= 12; i += 0.5) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.PORTAL, point, 8);
                point.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, point, 4);
            }
            
            // Damage enemies at teleport location
            for (Entity entity : player.getNearbyEntities(8, 8, 8)) {
                if (entity != player) {
                    dealDamage(entity, 18);
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0, false, false));
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.6f);
        }, 10);
        
        setCooldown(player, "Void Step", 18000);
    }

    private void useSoulRequiem(Player player) {
        if (isOnCooldown(player, "Soul Requiem")) return;
        
        if (soulCount < 3) {
            player.sendMessage("§cNeed at least 3 souls to unleash Requiem!");
            return;
        }
        
        Location loc = player.getLocation();
        
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.4f);
        
        // Dramatic charge-up with expanding dark aura
        for (int i = 0; i < 40; i++) {
            final int finalI = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double radius = 5 + finalI * 0.5;
                for (int j = 0; j < 8; j++) {
                    double angle = (j / 8.0) * 2 * Math.PI;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + 1 + Math.random() * 3, z);
                    
                    particleLoc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 5);
                    particleLoc.getWorld().spawnParticle(Particle.SQUID_INK, particleLoc, 3);
                }
            }, finalI * 3);
        }
        
        // Massive soul explosion
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            double explosionRadius = 8 + soulCount;
            
            for (int i = 0; i < 100; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * explosionRadius;
                double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = loc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(loc.getWorld(), x, y, z);
                
                particleLoc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 10);
                particleLoc.getWorld().spawnParticle(Particle.SQUID_INK, particleLoc, 8);
                particleLoc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 5);
            }
            
            // Devastating damage based on souls
            for (Entity entity : player.getNearbyEntities(explosionRadius, explosionRadius, explosionRadius)) {
                if (entity != player) {
                    double damage = storedDamage + (soulCount * 15);
                    dealDamage(entity, damage);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 300, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 300, 4, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 200, 0, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 2, false, false));
                    }
                }
            }
            
            // Reset soul count
            soulCount = 0;
            storedDamage = 0;
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 2.5f, 0.2f);
            playSound(player, Sound.ENTITY_WITHER_DEATH, 1.5f, 0.5f);
        }, 120);
        
        setCooldown(player, "Soul Requiem", 45000);
    }

    protected void markPlayer(Player target) {
        if (target instanceof Player) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, false));
        }
    }

    public void onHit(Player player, Entity target) {
        // Store damage from hits
        storedDamage += 3;
        
        // Mark target with ominous glow
        if (target instanceof Player) {
            markPlayer((Player) target);
        }
    }
}

