package com.astralmajestica.managers;

import com.astralmajestica.AstralMajestica;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MarkManager {

    private final AstralMajestica plugin;
    private final Map<UUID, MarkData> markedPlayers;

    public MarkManager(AstralMajestica plugin) {
        this.plugin = plugin;
        this.markedPlayers = new HashMap<>();
    }

    public void markPlayer(Player target, Color color, long durationMillis, String weaponName) {
        UUID uuid = target.getUniqueId();
        markedPlayers.put(uuid, new MarkData(color, System.currentTimeMillis() + durationMillis, weaponName));
        
        // Apply glowing effect with color
        target.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, (int) (durationMillis / 50), 0, false, false));
        
        // Schedule removal
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (markedPlayers.containsKey(uuid)) {
                markedPlayers.remove(uuid);
            }
        }, durationMillis / 50);
    }

    public boolean isMarked(Player target) {
        return markedPlayers.containsKey(target.getUniqueId());
    }

    public Color getMarkColor(Player target) {
        MarkData data = markedPlayers.get(target.getUniqueId());
        return data != null ? data.color : null;
    }

    public String getMarkWeapon(Player target) {
        MarkData data = markedPlayers.get(target.getUniqueId());
        return data != null ? data.weaponName : null;
    }

    public void removeMark(Player target) {
        markedPlayers.remove(target.getUniqueId());
        target.removePotionEffect(PotionEffectType.GLOWING);
    }

    private static class MarkData {
        final Color color;
        final long expiry;
        final String weaponName;

        MarkData(Color color, long expiry, String weaponName) {
            this.color = color;
            this.expiry = expiry;
            this.weaponName = weaponName;
        }
    }
}
