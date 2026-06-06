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

public class Sunbreak extends AstralWeapon {

    private int consecutiveHits = 0;
    private long lastHitTime = 0;

    public Sunbreak(AstralMajestica plugin) {
        super(plugin, "Sunbreak", Material.NETHERITE_SPEAR, "☀️", 
              TextColor.color(255, 165, 0), TextColor.color(255, 69, 0), 
              Color.fromRGB(255, 165, 0));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ☀️ Solar Beam - Piercing sunlight beam").color(secondaryColor));
        lore.add(Component.text("  ☀️ Solar Strike - Pillars of sunlight").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ☀️ Escalating Fury - Consecutive hits increase damage").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Owned by: " + plugin.getName()).color(secondaryColor).decorate(TextDecoration.ITALIC));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Solar Beam, Solar Strike").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Escalating Fury - Consecutive hits increase damage").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 2;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Solar Beam";
            case 1: return "Solar Strike";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useSolarBeam(player);
                break;
            case 1:
                useSolarStrike(player);
                break;
        }
    }

    private void useSolarBeam(Player player) {
        if (isOnCooldown(player, "Solar Beam")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location endLoc = eyeLoc.clone().add(direction.multiply(25));
        
        getVFX().sunbreakBeam(eyeLoc, endLoc);
        
        for (Entity entity : player.getNearbyEntities(25, 25, 25)) {
            if (entity != player) {
                Location entityLoc = entity.getLocation();
                Vector beamDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                double dot = beamDir.dot(toEntity);
                
                if (dot > 0.9 && entityLoc.distance(eyeLoc) <= 25) {
                    double damage = 12;
                    if (entity.getFireTicks() > 0) {
                        damage = 18;
                    }
                    dealDamage(entity, damage);
                    entity.setFireTicks(60);
                }
            }
        }
        
        playSound(player, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.5f);
        setCooldown(player, "Solar Beam", 30000);
    }

    private void useSolarStrike(Player player) {
        if (isOnCooldown(player, "Solar Strike")) return;
        
        Location center = player.getLocation();
        getVFX().sunbreakPillars(center);
        
        for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
            if (entity != player) {
                dealDamage(entity, 15);
                entity.setFireTicks(80);
            }
        }
        
        playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.5f);
        setCooldown(player, "Solar Strike", 30000);
    }

    public void onHit(Player player, Entity target) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastHitTime > 3000) {
            consecutiveHits = 0;
        }
        
        consecutiveHits = Math.min(consecutiveHits + 1, 10);
        lastHitTime = currentTime;
        
        double bonusDamage = consecutiveHits * 0.5;
        dealDamage(target, bonusDamage);
    }
}
