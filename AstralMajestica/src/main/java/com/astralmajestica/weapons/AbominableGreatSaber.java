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
        super(plugin, "Abominable Greatsaber", Material.NETHERITE_SWORD, "🗡️", 
              TextColor.color(139, 0, 0), TextColor.color(75, 0, 75), 
              Color.fromRGB(139, 0, 0));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🗡️ Blood Pact - Sacrifice health for power").color(secondaryColor));
        lore.add(Component.text("  🗡️ Severing Strike - Cut through defenses").color(secondaryColor));
        lore.add(Component.text("  🗡️ Blood Moon - Transform into abomination").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🗡️ Vampiric Thirst - Lifesteal on hit").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Blood Pact, Severing Strike, Blood Moon").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Vampiric Thirst - Lifesteal on hit").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Blood Pact";
            case 1: return "Severing Strike";
            case 2: return "Blood Moon";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useBloodPact(player);
                break;
            case 1:
                useSeveringStrike(player);
                break;
            case 2:
                useBloodMoon(player);
                break;
        }
    }

    private void useBloodPact(Player player) {
        if (isOnCooldown(player, "Blood Pact")) return;
        
        double healthCost = player.getHealth() * 0.3;
        if (player.getHealth() <= healthCost + 2) {
            player.sendMessage("§cNot enough health to sacrifice!");
            return;
        }
        
        player.setHealth(player.getHealth() - healthCost);
        playSound(player, Sound.ENTITY_PLAYER_HURT, 1.0f, 0.8f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 400, 3, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 400, 2, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 400, 2, false, false));
            
            Location loc = player.getLocation();
            for (int i = 0; i < 20; i++) {
                final int finalI = i;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    double angle = Math.random() * 2 * Math.PI;
                    double radius = 3;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + 1, z);
                    particleLoc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 10);
                }, finalI * 2);
            }
            
            playSound(player, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.7f);
        }, 10);
        
        setCooldown(player, "Blood Pact", 25000);
    }

    private void useSeveringStrike(Player player) {
        if (isOnCooldown(player, "Severing Strike")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        
        playSound(player, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 0.6f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location endLoc = eyeLoc.clone().add(direction.multiply(10));
            
            for (double i = 0; i <= 10; i += 0.2) {
                Location point = eyeLoc.clone().add(direction.clone().multiply(i));
                point.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, point, 8);
                point.getWorld().spawnParticle(Particle.SWEEP_ATTACK, point, 1);
            }
            
            for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
                if (entity != player) {
                    Location entityLoc = entity.getLocation();
                    Vector slashDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                    double dot = slashDir.dot(toEntity);
                    
                    if (dot > 0.8 && entityLoc.distance(eyeLoc) <= 10) {
                        dealDamage(entity, 35);
                        
                        if (entity instanceof Player) {
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 2, false, false));
                            ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 1, false, false));
                        }
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.8f);
        }, 8);
        
        setCooldown(player, "Severing Strike", 18000);
    }

    private void useBloodMoon(Player player) {
        if (isOnCooldown(player, "Blood Moon")) return;
        
        Location loc = player.getLocation();
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.4f);
        
        for (int i = 0; i < 50; i++) {
            final int finalI = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                double radius = 5 + finalI * 0.3;
                for (int j = 0; j < 12; j++) {
                    double angle = (j / 12.0) * 2 * Math.PI;
                    double x = loc.getX() + radius * Math.cos(angle);
                    double z = loc.getZ() + radius * Math.sin(angle);
                    Location particleLoc = new Location(loc.getWorld(), x, loc.getY() + 2 + Math.random() * 2, z);
                    particleLoc.getWorld().spawnParticle(Particle.DRIPPING_OBSIDIAN_TEAR, particleLoc, 5);
                    particleLoc.getWorld().spawnParticle(Particle.REDSTONE, particleLoc, 3);
                }
            }, finalI * 2);
        }
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 600, 4, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 600, 3, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 600, 3, false, false));
            player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 600, 2, false, false));
            
            for (Entity entity : player.getNearbyEntities(15, 15, 15)) {
                if (entity != player) {
                    dealDamage(entity, 40);
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 300, 3, false, false));
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 300, 3, false, false));
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.3f);
            playSound(player, Sound.ENTITY_WITHER_DEATH, 1.5f, 0.5f);
        }, 100);
        
        setCooldown(player, "Blood Moon", 60000);
    }

    public void onHit(Player player, Entity target) {
        // Lifesteal on hit
        double healAmount = 2;
        player.setHealth(Math.min(player.getHealth() + healAmount, player.getMaxHealth()));
        
        if (target instanceof Player) {
            markPlayer((Player) target);
        }
    }

    public void onKill(Player player) {
        // Full heal on kill
        player.setHealth(player.getMaxHealth());
    }

    protected void markPlayer(Player target) {
        if (target instanceof Player) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, false));
        }
    }

    public void applyPassive(Player player) {
        showPassiveIndication(player);
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    public void applyPassive(Player player, boolean holdingWeapon) {
        int duration = holdingWeapon ? 180 : 140; // 9 seconds when holding, 7 seconds when not
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, duration, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, duration, 0, false, false));
    }
}


