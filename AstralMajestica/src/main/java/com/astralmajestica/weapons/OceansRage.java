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

public class OceansRage extends AstralWeapon {

    public OceansRage(AstralMajestica plugin) {
        super(plugin, "Ocean's Rage", Material.TRIDENT, "🌊", 
              TextColor.color(0, 191, 255), TextColor.color(0, 0, 139), 
              Color.fromRGB(0, 191, 255));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌊 Whirlpool - Pull and push enemies").color(secondaryColor));
        lore.add(Component.text("  🌊 Tidal Slam - Launch and slam down").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🌊 Ocean's Blessing - Speed II, Dolphin Grace, Water Breathing").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Owned by: " + plugin.getName()).color(secondaryColor).decorate(TextDecoration.ITALIC));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Whirlpool, Tidal Slam").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Ocean's Blessing - Speed II, Dolphin Grace, Water Breathing").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 2;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Whirlpool";
            case 1: return "Tidal Slam";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useWhirlpool(player);
                break;
            case 1:
                useTidalSlam(player);
                break;
        }
    }

    private void useWhirlpool(Player player) {
        if (isOnCooldown(player, "Whirlpool")) return;
        
        Location center = player.getLocation();
        getVFX().oceansRageWhirlpool(center);
        
        for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
            if (entity != player) {
                Vector toCenter = center.toVector().subtract(entity.getLocation().toVector()).normalize();
                entity.setVelocity(toCenter.multiply(0.3));
                
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    Vector pushAway = entity.getLocation().toVector().subtract(center.toVector()).normalize();
                    entity.setVelocity(pushAway.multiply(1.5));
                    dealDamage(entity, 12);
                }, 40);
            }
        }
        
        playSound(player, Sound.ENTITY_PLAYER_SPLASH, 1.0f, 1.0f);
        setCooldown(player, "Whirlpool", 30000);
    }

    private void useTidalSlam(Player player) {
        if (isOnCooldown(player, "Tidal Slam")) return;
        
        Location start = player.getLocation();
        Vector up = new Vector(0, 2, 0);
        player.setVelocity(up);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location targetLoc = player.getLocation();
            getVFX().oceansRageSlam(targetLoc);
            
            for (Entity entity : player.getNearbyEntities(5, 5, 5)) {
                if (entity != player) {
                    dealDamage(entity, 15);
                    
                    if (entity instanceof Player) {
                        Player target = (Player) entity;
                        target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 400, 0, false, false));
                        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 400, 0, false, false));
                    }
                }
            }
            
            dealDamage(player, 5);
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.5f);
        }, 20);
        
        playSound(player, Sound.ENTITY_PLAYER_SPLASH, 1.0f, 1.0f);
        setCooldown(player, "Tidal Slam", 30000);
    }

    public void applyPassive(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 1, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, Integer.MAX_VALUE, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.WATER_BREATHING, Integer.MAX_VALUE, 0, false, false));
    }
}
