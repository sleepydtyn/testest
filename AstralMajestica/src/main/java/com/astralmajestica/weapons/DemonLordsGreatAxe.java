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

import java.util.ArrayList;
import java.util.List;

public class DemonLordsGreatAxe extends AstralWeapon {

    private boolean nextHitCreatesCrater = false;

    public DemonLordsGreatAxe(AstralMajestica plugin) {
        super(plugin, "Demon Lord's Great Axe", Material.MACE, "👹", 
              TextColor.color(128, 0, 128), TextColor.color(75, 0, 130), 
              Color.fromRGB(128, 0, 128));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  👹 Demonic Roar - Weaken nearby enemies").color(secondaryColor));
        lore.add(Component.text("  👹 Crater Strike - Leave devastating crater").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  👹 Cursed Strikes - Hits apply Slowness I").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Owned by: " + plugin.getName()).color(secondaryColor).decorate(TextDecoration.ITALIC));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Demonic Roar, Crater Strike").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Cursed Strikes - Hits apply Slowness I").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 2;
    }

    @Override
    public String getAbilityName(int index) {
        switch (index) {
            case 0: return "Demonic Roar";
            case 1: return "Crater Strike";
            default: return "";
        }
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        switch (abilityIndex) {
            case 0:
                useDemonicRoar(player);
                break;
            case 1:
                useCraterStrike(player);
                break;
        }
    }

    private void useDemonicRoar(Player player) {
        if (isOnCooldown(player, "Demonic Roar")) return;
        
        Location center = player.getLocation();
        getVFX().demonLordsRoar(center);
        
        for (Entity entity : player.getNearbyEntities(10, 10, 10)) {
            if (entity != player && entity instanceof Player) {
                Player target = (Player) entity;
                target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 300, 0, false, false));
                target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 300, 0, false, false));
            }
        }
        
        playSound(player, Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 0.5f);
        setCooldown(player, "Demonic Roar", 30000);
    }

    private void useCraterStrike(Player player) {
        if (isOnCooldown(player, "Crater Strike")) return;
        
        nextHitCreatesCrater = true;
        
        playSound(player, Sound.ENTITY_WOLF_GROWL, 1.0f, 0.5f);
        
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            nextHitCreatesCrater = false;
        }, 100);
        
        setCooldown(player, "Crater Strike", 45000);
    }

    public void onHit(Player player, Entity target) {
        if (target instanceof Player) {
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 0, false, false));
        }
        
        if (nextHitCreatesCrater) {
            Location hitLoc = target.getLocation();
            getVFX().demonLordsCrater(hitLoc);
            
            for (Entity entity : player.getNearbyEntities(6, 6, 6)) {
                if (entity != player) {
                    dealDamage(entity, 12);
                }
            }
            
            nextHitCreatesCrater = false;
            playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.5f);
        }
    }
}
