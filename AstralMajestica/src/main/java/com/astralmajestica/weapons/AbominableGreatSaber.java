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

    public AbominableGreatSaber(AstralMajestica plugin) {
        super(plugin, "Abominable Great Saber", Material.NETHERITE_SWORD, "🗡️", 
              TextColor.color(128, 0, 128), TextColor.color(75, 0, 130), 
              Color.fromRGB(128, 0, 128));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🗡️ Corrupted Dash - Slash with purple trail").color(secondaryColor));
        lore.add(Component.text("  🗡️ Soul Mark - Mark and drain enemy").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passives:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🗡️ Abominable Vitality - Kills heal fully").color(secondaryColor));
        lore.add(Component.text("  🗡️ Infernal Resistance - Infinite Fire Resistance").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Owned by: " + plugin.getName()).color(secondaryColor).decorate(TextDecoration.ITALIC));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Corrupted Dash, Soul Mark").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passives: Abominable Vitality, Infernal Resistance").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 2;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Corrupted Dash";
            case 1: return "Soul Mark";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useCorruptedDash(player);
                break;
            case 1:
                useSoulMark(player);
                break;
        }
    }

    private void useCorruptedDash(Player player) {
        if (isOnCooldown(player, "Corrupted Dash")) return;
        
        Location start = player.getLocation().clone();
        Vector direction = player.getEyeLocation().getDirection().normalize();
        Location end = start.clone().add(direction.multiply(8));
        
        getVFX().abominableGreatSaberDash(start, end);
        
        player.teleport(end);
        
        for (Entity entity : player.getNearbyEntities(8, 8, 8)) {
            if (entity != player) {
                dealDamage(entity, 10);
                
                Location entityLoc = entity.getLocation();
                entityLoc.getBlock().setType(Material.CRYING_OBSIDIAN);
            }
        }
        
        playSound(player, Sound.ENTITY_WITHER_SPAWN, 1.0f, 0.5f);
        setCooldown(player, "Corrupted Dash", 30000);
    }

    private void useSoulMark(Player player) {
        if (isOnCooldown(player, "Soul Mark")) return;
        
        Player target = getNearestPlayer(player);
        if (target != null) {
            getVFX().abominableGreatSaberMark(target.getLocation());
            markPlayer(target);
            
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                plugin.getMarkManager().removeMark(target);
            }, 400);
        }
        
        playSound(player, Sound.ENTITY_WITHER_AMBIENT, 1.0f, 0.5f);
        setCooldown(player, "Soul Mark", 30000);
    }

    private Player getNearestPlayer(Player player) {
        Player nearest = null;
        double nearestDist = 10;
        
        for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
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
            player.setHealth(Math.min(player.getHealth() + 2, player.getMaxHealth()));
        }
    }

    public void onKill(Player player) {
        player.setHealth(player.getMaxHealth());
        
        for (org.bukkit.inventory.ItemStack item : player.getInventory().getArmorContents()) {
            if (item != null && item.getType().getMaxDurability() > 0) {
                item.setDurability((short) 0);
            }
        }
    }

    public void applyPassive(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
    }
}
