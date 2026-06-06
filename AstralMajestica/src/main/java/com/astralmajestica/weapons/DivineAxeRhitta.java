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

public class DivineAxeRhitta extends AstralWeapon {

    private int solarStacks = 0;

    public DivineAxeRhitta(AstralMajestica plugin) {
        super(plugin, "Divine Axe Rhitta", Material.MACE, "☀️", 
              TextColor.color(255, 165, 0), TextColor.color(255, 69, 0), 
              Color.fromRGB(255, 165, 0));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ☀️ Miniature Sun - Create burning sun").color(secondaryColor));
        lore.add(Component.text("  ☀️ Sun God's Judgment - Pillar of sunlight").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passives:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  ☀️ Rising Heat - Hits grant Solar Stacks").color(secondaryColor));
        lore.add(Component.text("  ☀️ Solar Power - Strength during daytime").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Owned by: " + plugin.getName()).color(secondaryColor).decorate(TextDecoration.ITALIC));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Miniature Sun, Sun God's Judgment").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passives: Rising Heat, Solar Power").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 2;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Miniature Sun";
            case 1: return "Sun God's Judgment";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useMiniatureSun(player);
                break;
            case 1:
                useSunGodsJudgment(player);
                break;
        }
    }

    private void useMiniatureSun(Player player) {
        if (isOnCooldown(player, "Miniature Sun")) return;
        
        Location target = player.getTargetBlock(null, 20).getLocation().add(0, 3, 0);
        getVFX().divineAxeRhittaSun(target);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            getVFX().divineAxeRhittaJudgment(target);
            
            for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
                if (entity != player && entity.getLocation().distance(target) <= 5) {
                    dealDamage(entity, 18);
                    entity.setFireTicks(60);
                    
                    if (entity instanceof Player) {
                        ((Player) entity).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 0, false, false));
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.5f);
        }, 60);
        
        playSound(player, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.5f);
        setCooldown(player, "Miniature Sun", 45000);
    }

    private void useSunGodsJudgment(Player player) {
        if (isOnCooldown(player, "Sun God's Judgment")) return;
        
        Player target = getNearestPlayer(player);
        if (target != null) {
            markPlayer(target);
            
            playSound(player, Sound.ENTITY_EVOKER_PREPARE_SUMMON, 1.0f, 0.5f);
            
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                Location targetLoc = target.getLocation();
                getVFX().divineAxeRhittaJudgment(targetLoc);
                
                dealDamage(target, 25);
                target.setFireTicks(100);
                
                playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.5f);
            }, 140);
        }
        
        setCooldown(player, "Sun God's Judgment", 45000);
    }

    private Player getNearestPlayer(Player player) {
        Player nearest = null;
        double nearestDist = 20;
        
        for (Entity entity : player.getNearbyEntities(20, 20, 20)) {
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
        solarStacks = Math.min(solarStacks + 1, 10);
        
        double bonusDamage = solarStacks * 0.5;
        dealDamage(target, bonusDamage);
    }

    public void applyPassive(Player player) {
        long time = player.getWorld().getTime();
        boolean isDay = time >= 0 && time < 12000;
        
        if (isDay) {
            double noon = 6000;
            double distanceFromNoon = Math.abs(time - noon);
            double strengthLevel = Math.max(0, 2 - (distanceFromNoon / 3000));
            
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, (int) strengthLevel, false, false));
        }
    }
}
