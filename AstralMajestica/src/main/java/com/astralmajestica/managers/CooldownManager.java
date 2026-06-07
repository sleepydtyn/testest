package com.astralmajestica.managers;

import com.astralmajestica.AstralMajestica;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CooldownManager {

    private final AstralMajestica plugin;
    private final Map<UUID, Map<String, Long>> cooldowns;

    public CooldownManager(AstralMajestica plugin) {
        this.plugin = plugin;
        this.cooldowns = new HashMap<>();
    }

    public void setCooldown(Player player, String ability, long cooldownMillis) {
        UUID uuid = player.getUniqueId();
        cooldowns.computeIfAbsent(uuid, k -> new HashMap<>()).put(ability, System.currentTimeMillis() + cooldownMillis);
    }

    public long getRemainingCooldown(Player player, String ability) {
        UUID uuid = player.getUniqueId();
        Map<String, Long> playerCooldowns = cooldowns.get(uuid);
        if (playerCooldowns == null) return 0;
        
        Long expiry = playerCooldowns.get(ability);
        if (expiry == null) return 0;
        
        long remaining = expiry - System.currentTimeMillis();
        return Math.max(0, remaining);
    }

    public boolean isOnCooldown(Player player, String ability) {
        return getRemainingCooldown(player, ability) > 0;
    }

    public void clearCooldown(Player player, String ability) {
        UUID uuid = player.getUniqueId();
        Map<String, Long> playerCooldowns = cooldowns.get(uuid);
        if (playerCooldowns != null) {
            playerCooldowns.remove(ability);
        }
    }

    public void clearAllCooldowns(Player player) {
        UUID uuid = player.getUniqueId();
        cooldowns.remove(uuid);
    }
}
