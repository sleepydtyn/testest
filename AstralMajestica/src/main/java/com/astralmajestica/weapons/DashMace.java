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

public class DashMace extends AstralWeapon {

    private int consecutiveHits = 0;
    private long lastHitTime = 0;

    public DashMace(AstralMajestica plugin) {
        super(plugin, "Dash Mace", Material.MACE, "🔨", 
              TextColor.color(128, 0, 128), TextColor.color(75, 0, 130), 
              Color.fromRGB(128, 0, 128));
    }

    @Override
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Abilities:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🔨 Sky Dash - Soar through the skies").color(secondaryColor));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Passive:").color(primaryColor).decorate(TextDecoration.BOLD));
        lore.add(Component.text("  🔨 Weakening Mark - Hits apply weakness").color(secondaryColor));
        return lore;
    }

    @Override
    protected Component getAbilityLore() {
        return Component.text("✦ Abilities: Sky Dash").color(primaryColor);
    }

    @Override
    protected Component getPassiveLore() {
        return Component.text("✦ Passive: Weakening Mark - Hits apply weakness").color(primaryColor);
    }

    @Override
    public int getAbilityCount() {
        return 1;
    }

    @Override
    public String getAbilityName(int index) {
        return "Sky Dash";
    }

    @Override
    public void useAbility(Player player, int abilityIndex) {
        useSkyDash(player);
    }

    private void useSkyDash(Player player) {
        if (isOnCooldown(player, "Sky Dash")) return;
        
        Location startLoc = player.getLocation().clone();
        Vector direction = player.getEyeLocation().getDirection().normalize();
        direction.setY(0.5);
        direction.multiply(3.0);
        
        player.setVelocity(direction);
        player.setFallDistance(0);
        
        playSound(player, Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 1.0f);
        
        // Create smooth purple dash trail using VFXShapes
        try {
            com.astralmajestica.vfx.VFXShapes vfxShapes = new com.astralmajestica.vfx.VFXShapes(plugin);
            vfxShapes.createDashTrail(player, org.bukkit.Color.fromRGB(128, 0, 128), 15);
        } catch (Exception e) {
            // Fallback to simple particles if VFXShapes fails
            for (int i = 0; i < 10; i++) {
                final int finalI = i;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    Location currentLoc = player.getLocation();
                    Location trailLoc = currentLoc.clone();
                    trailLoc.getWorld().spawnParticle(Particle.CLOUD, trailLoc, 5);
                    trailLoc.getWorld().spawnParticle(Particle.DUST, trailLoc, 3, new Particle.DustOptions(Color.fromRGB(128, 0, 128), 1.0f));
                }, finalI * 2);
            }
        }
        
        setCooldown(player, "Sky Dash", 8000);
    }

    public void onHit(Player player, Entity target) {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastHitTime > 2000) {
            consecutiveHits = 0;
        }
        
        consecutiveHits++;
        lastHitTime = currentTime;
        
        if (target instanceof Player) {
            ((Player) target).addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 600, 0, false, false));
        }
    }
}
