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

public class AbominableGreatSaber extends AstralWeapon {

    private int bloodStacks = 0;

    public AbominableGreatSaber(AstralMajestica plugin) {
        super(plugin, "Abominable Great Saber", Material.NETHERITE_SWORD, "🗡️", 
              TextColor.color(139, 0, 0), TextColor.color(75, 0, 75), 
              Color.fromRGB(139, 0, 0));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🗡️ Blood Frenzy - Consume blood for power").color(secondaryColor));
        lore.add(Component.text("  🗡️ Crimson Slash - Devastating bleed attack").color(secondaryColor));
        lore.add(Component.text("  🗡️ Abominable Wrath - Unleash stored blood").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🗡️ Blood Thirst - Heal on kill, stack blood").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Blood Frenzy, Crimson Slash, Abominable Wrath").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Blood Thirst - Heal on kill, stack blood").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Blood Frenzy";
            case 1: return "Crimson Slash";
            case 2: return "Abominable Wrath";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useBloodFrenzy(player);
                break;
            case 1:
                useCrimsonSlash(player);
                break;
            case 2:
                useAbominableWrath(player);
                break;
        }
    }

    private void useBloodFrenzy(Player player) {
        if (isOnCooldown(player, "Blood Frenzy")) return;
        
        Location loc = player.getLocation();
        
        // Dramatic activation
        playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Blood frenzy effect
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 300, 2 + bloodStacks, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 300, 1 + bloodStacks, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 300, 1, false, false));
            
            // Visual effect
            for (int i = 0; i < 30; i++) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    double angle = Math.random() * 2 * Math.PI;
                    double radius = 2 + Math.random() * 2;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + 1 + Math.random(), z);
                    
                    loc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 8);
                    loc.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 5);
                }, i * 3);
            }
            
            playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.8f);
        }, 15);
        
        setCooldown(player, "Blood Frenzy", 20000);
    }

    private void useCrimsonSlash(Player player) {
        if (isOnCooldown(player, "Crimson Slash")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        // Charge-up
        playSound(player, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 0.8f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location endLoc = eyeLoc.clone().add(direction.multiply(12));
            
            // Create crimson trail
            for (double i = 0; i <= 12; i += 0.3) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, point, 10);
                point.getWorld().spawnParticle(Particle.REDSTONE, point, 8);
            }
            
            // Damage and bleed effect
            for (Entity entity : player.getNearbyEntities(12, 12, 12)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector slashDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = slashDir.dot(toEntity);
                    
                    if (dot > 0.75 && entityLoc.distance(eyeLoc) <= 12) {
                        dealDamage(entity, 25 + bloodStacks * 5);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 150, 1 + bloodStacks, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 150, 1, false, false));
                        }
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.7f);
        }, 10);
        
        setCooldown(player, "Crimson Slash", 15000);
    }

    private void useAbominableWrath(Player player) {
        if (isOnCooldown(player, "Abominable Wrath")) return;
        
        if (bloodStacks == 0) {
            player.sendMessage("§cNo blood stacks to unleash!");
            return;
        }
        
        Location loc = player.getLocation();
        
        // Ultimate activation
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            playSound(player, Sound.ENTITY_WITHER_BREAK_BLOCK, 1.0f, 0.8f);
        }, 20);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            // Blood explosion
            double explosionRadius = 8 + bloodStacks;
            
            for (int i = 0; i < 100; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double r = Math.random() * explosionRadius;
                double x = loc.getX() + r * Math.sin(phi) * Math.cos(theta);
                double y = loc.getY() + r * Math.sin(phi) * Math.sin(theta);
                double z = loc.getZ() + r * Math.cos(phi);
                Location particleLoc = new Location(loc.getWorld(), x, y, z);
                
                loc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 12);
                loc.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 10);
                loc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 5);
            }
            
            // Devastating damage
            for (Entity entity : player.getNearbyEntities(explosionRadius, explosionRadius, explosionRadius)) {
                if (entity != player) {
                    double damage = 30 + bloodStacks * 8;
                    dealDamage(entity, damage);
                    
                    Vector knockback = entity.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(3);
                    knockback.setY(2);
                    entity.setVelocity(knockback);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 250, 2 + bloodStacks, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 250, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 150, 0, false, false));
                    }
                }
            }
            
            // Heal player based on blood stacks
            double healAmount = bloodStacks * 2;
            player.setHealth(Math.min(player.getHealth() + healAmount, player.getMaxHealth()));
            
            // Reset blood stacks
            bloodStacks = 0;
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.3f);
            playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.6f);
        }, 40);
        
        setCooldown(player, "Abominable Wrath", 45000);
    }

    public void onHit(Player player, Entity target) {
        // Gain blood stack on hit
        if (bloodStacks < 10) {
            bloodStacks++;
        }
        
        // Mark target
        if (target instanceof Player) {
            markPlayer((Player) target);
        }
    }

    public void onKill(Player player) {
        // Full heal on kill
        player.setHealth(player.getMaxHealth());
        
        // Gain extra blood stacks
        if (bloodStacks < 10) {
            bloodStacks = Math.min(bloodStacks + 3, 10);
        }
        
        // Repair armor
        for (org.bukkit.inventory.ItemStack item : player.getInventory().getArmorContents()) {
            if (item != null && item.getType().getMaxDurability() > 0) {
                item.setDurability((short) 0);
            }
        }
    }

    private void markPlayer(Player target) {
        if (target instanceof Player) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, false));
        }
    }

    public void applyPassive(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0, false, false));
    }
}
