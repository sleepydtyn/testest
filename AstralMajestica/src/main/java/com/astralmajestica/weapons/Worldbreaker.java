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

public class Worldbreaker extends AstralWeapon {

    public Worldbreaker(AstralMajestica plugin) {
        super(plugin, "Worldbreaker", Material.MACE, "💥", 
              TextColor.color(255, 0, 0), TextColor.color(255, 165, 0), 
              Color.fromRGB(255, 0, 0));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  💥 Sky Soar - Ascend and crash down").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  💥 Unstoppable Force - Speed I, Strength II").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Owned by: " + plugin.getName()).color(secondaryColor).decorate(TextDecoration.ITALIC));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Sky Soar").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Unstoppable Force - Speed I, Strength II").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 1;
    }

    @Override
    public String getAbilityName(int index) {
        return "Sky Soar";
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        useSkySoar(player);
    }

    private void useSkySoar(Player player) {
        if (isOnCooldown(player, "Sky Soar")) return;
        
        Location start = player.getLocation();
        Vector up = new Vector(0, 3, 0);
        player.setVelocity(up);
        
        playSound(player, Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Location impactLoc = player.getLocation();
            getVFX().worldbreakerSoar(start, impactLoc);
            getVFX().worldbreakerImpact(impactLoc);
            
            for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
                if (entity != player) {
                    dealDamage(entity, 20);
                    
                    if (entity instanceof Player) {
                        Player target = (Player) entity;
                        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 10, false, false));
                    }
                }
            }
            
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.5f);
        }, 40);
        
        setCooldown(player, "Sky Soar", 30000);
    }

    public void applyPassive(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, Integer.MAX_VALUE, 1, false, false));
    }
}
