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

public class EdgeOfAstralPlane extends AstralWeapon {

    private int hitCounter = 0;
    private long lastHitTime = 0;

    public EdgeOfAstralPlane(AstralMajestica plugin) {
        super(plugin, "Edge of the Astral Plane", Material.NETHERITE_SWORD, "🌌", 
              TextColor.color(128, 0, 128), TextColor.color(255, 0, 0), 
              Color.fromRGB(128, 0, 128));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌌 Dimensional Slash - Anime-style slice").color(secondaryColor));
        lore.add(Component.text("  🌌 Void Pull - Drag and freeze enemies").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passives:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌌 Potent Restock - 15th hit restores effects").color(secondaryColor));
        lore.add(Component.text("  🌌 Mark of Void - Hits mark enemies").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Owned by: " + plugin.getName()).color(secondaryColor).decorate(TextDecoration.ITALIC));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Dimensional Slash, Void Pull").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passives: Potent Restock, Mark of Void").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 2;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Dimensional Slash";
            case 1: return "Void Pull";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useDimensionalSlash(player);
                break;
            case 1:
                useVoidPull(player);
                break;
        }
    }

    private void useDimensionalSlash(Player player) {
        if (isOnCooldown(player, "Dimensional Slash")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location endLoc = eyeLoc.clone().add(direction.multiply(5));
        
        getVFX().edgeOfAstralPlaneSlash(eyeLoc, endLoc);
        
        for (Entity entity : player.getNearbyEntities(5, 5, 5)) {
            if (entity != player) {
                dealDamage(entity, 8);
                
                if (entity instanceof Player) {
                    Player target = (Player) entity;
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, 200, 0, false, false));
                    target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 0, false, false));
                }
            }
        }
        
        playSound(player, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.0f, 0.5f);
        setCooldown(player, "Dimensional Slash", 45000);
    }

    private void useVoidPull(Player player) {
        if (isOnCooldown(player, "Void Pull")) return;
        
        Location center = player.getLocation();
        getVFX().edgeOfAstralPlanePull(center);
        
        for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
            if (entity != player) {
                Vector toCenter = center.toVector().subtract(entity.getLocation().toVector()).normalize();
                entity.setVelocity(toCenter.multiply(0.5));
                
                if (entity instanceof Player) {
                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 10, false, false));
                    }, 20);
                }
            }
        }
        
        playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 0.5f);
        setCooldown(player, "Void Pull", 45000);
    }

    public void onHit(Player player, Entity target) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastHitTime > 5000) {
            hitCounter = 0;
        }
        
        hitCounter++;
        lastHitTime = currentTime;
        
        if (hitCounter % 15 == 0 && !isOnCooldown(player, "Potent Restock")) {
            if (player.getActivePotionEffects().isEmpty()) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 1200, 1, false, false));
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 1200, 0, false, false));
                player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 1200, 0, false, false));
            } else {
                for (PotionEffect effect : player.getActivePotionEffects()) {
                    player.addPotionEffect(new PotionEffect(effect.getType(), 
                        effect.getDuration() + 600, effect.getAmplifier(), false, false));
                }
            }
            setCooldown(player, "Potent Restock", 30000);
        }
        
        markPlayer((Player) target);
    }
}
