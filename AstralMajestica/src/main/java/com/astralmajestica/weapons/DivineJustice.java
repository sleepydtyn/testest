package com.astralmajestica.weapons;

import com.astralmajestica.AstralMajestica;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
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

public class DivineJustice extends AstralWeapon {

    public DivineJustice(AstralMajestica plugin) {
        super(plugin, "Divine Justice", Material.NETHERITE_SPEAR, "⚡", 
              TextColor.color(255, 255, 255), TextColor.color(200, 200, 200), 
              Color.fromRGB(255, 255, 255));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ⚡ Teleport Dash - Swift strike with trail").color(secondaryColor));
        lore.add(Component.text("  ⚡ Sunbeam - Piercing sunlight beam").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ⚡ Solar Mark - Marked enemies regenerate damage").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Owned by: " + plugin.getName()).color(secondaryColor).decorate(TextDecoration.ITALIC));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Teleport Dash, Sunbeam").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Solar Mark - Marked enemies regenerate damage").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 2;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Teleport Dash";
            case 1: return "Sunbeam";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useTeleportDash(player);
                break;
            case 1:
                useSunbeam(player);
                break;
        }
    }

    private void useTeleportDash(Player player) {
        if (isOnCooldown(player, "Teleport Dash")) return;
        
        Location start = player.getLocation().clone();
        Vector direction = player.getEyeLocation().getDirection().normalize();
        Location end = start.clone().add(direction.multiply(10));
        
        getVFX().divineJusticeDashTrail(start, end);
        
        player.teleport(end);
        
        for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
            if (entity != player && entity.getLocation().distance(start.clone().add(direction.multiply(entity.getLocation().distance(start)))) <= 2) {
                dealDamage(entity, 6);
            }
        }
        
        playSound(player, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
        setCooldown(player, "Teleport Dash", 30000);
    }

    private void useSunbeam(Player player) {
        if (isOnCooldown(player, "Sunbeam")) return;
        
        Location eyeLoc = player.getEyeLocation();
        Vector direction = eyeLoc.getDirection().normalize();
        Location endLoc = eyeLoc.clone().add(direction.multiply(25));
        
        getVFX().divineJusticeSunbeam(eyeLoc, endLoc);
        
        for (Entity entity : player.getNearbyEntities(25, 25, 25)) {
            if (entity != player) {
                Location entityLoc = entity.getLocation();
                Vector beamDir = endLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                Vector toEntity = entityLoc.toVector().subtract(eyeLoc.toVector()).normalize();
                double dot = beamDir.dot(toEntity);
                
                if (dot > 0.9 && entityLoc.distance(eyeLoc) <= 25) {
                    double damage = 10;
                    if (entity.getFireTicks() > 0) {
                        damage = 15;
                    }
                    dealDamage(entity, damage);
                }
            }
        }
        
        playSound(player, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 1.0f);
        setCooldown(player, "Sunbeam", 25000);
    }

    public void applyPassive(Player player) {
        // Passive is handled through marking system
    }
}
