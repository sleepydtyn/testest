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

public class MysticalSpellblade extends AstralWeapon {

    private boolean empowered = false;
    private int markHits = 0;
    private Player markedTarget = null;

    public MysticalSpellblade(AstralMajestica plugin) {
        super(plugin, "Mystical Spellblade", Material.NETHERITE_SWORD, "✨", 
              TextColor.color(255, 105, 180), TextColor.color(128, 0, 128), 
              Color.fromRGB(255, 105, 180));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ✨ Arcane Shield - Gain 8 absorption hearts").color(secondaryColor));
        lore.add(Component.text("  ✨ Mystic Empowerment - Boost damage & magic bolts").color(secondaryColor));
        lore.add(Component.text("  ✨ Detonation Mark - Mark for explosive damage").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Owned by: " + plugin.getName()).color(secondaryColor).decorate(TextDecoration.ITALIC));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Arcane Shield, Mystic Empowerment, Detonation Mark").color(primaryColor);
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
            case 0: return "Arcane Shield";
            case 1: return "Mystic Empowerment";
            case 2: return "Detonation Mark";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useArcaneShield(player);
                break;
            case 1:
                useMysticEmpowerment(player);
                break;
            case 2:
                useDetonationMark(player);
                break;
        }
    }

    private void useArcaneShield(Player player) {
        if (isOnCooldown(player, "Arcane Shield")) return;
        
        getVFX().mysticalSpellbladeAbsorb(player.getLocation());
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 400, 3, false, false));
        
        playSound(player, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        setCooldown(player, "Arcane Shield", 15000);
    }

    private void useMysticEmpowerment(Player player) {
        if (isOnCooldown(player, "Mystic Empowerment")) return;
        
        empowered = true;
        getVFX().mysticalSpellbladeEmpower(player.getLocation());
        
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 300, 0, false, false));
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            empowered = false;
        }, 300);
        
        playSound(player, Sound.ENTITY_EVOKER_CAST_SPELL, 1.0f, 1.0f);
        setCooldown(player, "Mystic Empowerment", 45000);
    }

    private void useDetonationMark(Player player) {
        if (isOnCooldown(player, "Detonation Mark")) return;
        
        Player target = getNearestPlayer(player);
        if (target != null) {
            markedTarget = target;
            markHits = 0;
            markPlayer(target);
            
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (markedTarget != null && markedTarget.isOnline()) {
                    double damage = markHits * 3;
                    getVFX().mysticalSpellbladeExplosion(markedTarget.getLocation());
                    dealDamage(markedTarget, damage);
                    markedTarget = null;
                    markHits = 0;
                }
            }, 100);
        }
        
        playSound(player, Sound.ENTITY_EVOKER_PREPARE_ATTACK, 1.0f, 0.5f);
        setCooldown(player, "Detonation Mark", 45000);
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
        if (empowered) {
            Location eyeLoc = player.getEyeLocation();
            Vector direction = target.getLocation().toVector().subtract(eyeLoc.toVector()).normalize();
            getVFX().mysticalSpellbladeBolt(eyeLoc, target.getLocation());
            dealDamage(target, 2);
        }
        
        if (markedTarget == target) {
            markHits++;
        }
    }
}
