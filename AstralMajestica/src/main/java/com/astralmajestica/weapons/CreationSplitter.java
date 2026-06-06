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
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class CreationSplitter extends AstralWeapon {

    private double storedDamage = 0;

    public CreationSplitter(AstralMajestica plugin) {
        super(plugin, "Creation Splitter", Material.NETHERITE_SWORD, "⚡", 
              TextColor.color(255, 0, 0), TextColor.color(0, 0, 0), 
              Color.fromRGB(255, 0, 0));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ⚡ Rift Teleport - Teleport behind enemy").color(secondaryColor));
        lore.add(Component.text("  ⚡ Dimensional Rift - Traveling slash").color(secondaryColor));
        lore.add(Component.text("  ⚡ Damage Detonation - Release stored damage").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Owned by: " + plugin.getName()).color(secondaryColor).decorate(TextDecoration.ITALIC));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Rift Teleport, Dimensional Rift, Damage Detonation").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: None").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 3;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Rift Teleport";
            case 1: return "Dimensional Rift";
            case 2: return "Damage Detonation";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useRiftTeleport(player);
                break;
            case 1:
                useDimensionalRift(player);
                break;
            case 2:
                useDamageDetonation(player);
                break;
        }
    }

    private void useRiftTeleport(Player player) {
        if (isOnCooldown(player, "Rift Teleport")) return;
        
        Player target = getNearestPlayer(player);
        if (target != null) {
            Location start = player.getLocation();
            Location targetLoc = target.getLocation();
            Vector behind = targetLoc.getDirection().multiply(-1).normalize();
            Location end = targetLoc.clone().add(behind);
            
            getVFX().creationSplitterTeleport(start, end);
            player.teleport(end);
            
            playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
        }
        
        setCooldown(player, "Rift Teleport", 20000);
    }

    private void useDimensionalRift(Player player) {
        if (isOnCooldown(player, "Dimensional Rift")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location endLoc = eyeLoc.clone().add(direction.multiply(12));
        
        getVFX().creationSplitterRift(eyeLoc, endLoc);
        
        for (Entity entity : player.getNearbyEntities(12, 12, 12)) {
            if (entity != player) {
                Location entityLoc = entity.getLocation();
                Vector riftDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                double dot = riftDir.dot(toEntity);
                
                if (dot > 0.8 && entityLoc.distance(eyeLoc) <= 12) {
                    dealDamage(entity, 10);
                }
            }
        }
        
        playSound(player, Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 0.5f);
        setCooldown(player, "Dimensional Rift", 30000);
    }

    private void useDamageDetonation(Player player) {
        if (isOnCooldown(player, "Damage Detonation")) return;
        
        Player target = getNearestPlayer(player);
        if (target != null && storedDamage > 0) {
            getVFX().creationSplitterDetonate(target.getLocation());
            dealDamage(target, storedDamage);
            storedDamage = 0;
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.5f);
        }
        
        setCooldown(player, "Damage Detonation", 10000);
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
        if (plugin.getMarkManager().isMarked((Player) target)) {
            storedDamage += 2;
        }
    }
}
