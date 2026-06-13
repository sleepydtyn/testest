package com.astralmajestica.managers;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.weapons.AstralWeapon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NametagManager {
    
    private final AstralMajestica plugin;
    private final Map<UUID, String> originalNames = new HashMap<>();
    
    public NametagManager(AstralMajestica plugin) {
        this.plugin = plugin;
    }
    
    public void updatePlayerNametag(Player player, AstralWeapon weapon) {
        if (weapon == null) {
            restoreOriginalName(player);
            return;
        }
        
        UUID uuid = player.getUniqueId();
        
        // Store original name if not stored
        if (!originalNames.containsKey(uuid)) {
            originalNames.put(uuid, player.getName());
        }
        
        String symbol = weapon.getSymbol();
        TextColor color = weapon.getPrimaryColor();
        
        // Create nametag with symbol at beginning and end
        Component displayName = Component.text(symbol + " ")
                .color(color)
                .append(Component.text(player.getName()))
                .append(Component.text(" " + symbol).color(color));
        
        // Set both display name (above head) and player list name (tab)
        player.customName(displayName);
        player.setCustomNameVisible(true);
        player.displayName(displayName);
        player.playerListName(displayName);
    }
    
    public void restoreOriginalName(Player player) {
        UUID uuid = player.getUniqueId();
        
        if (originalNames.containsKey(uuid)) {
            String originalName = originalNames.get(uuid);
            Component displayName = Component.text(originalName);
            
            player.customName(null);
            player.setCustomNameVisible(false);
            player.displayName(displayName);
            player.playerListName(displayName);
            
            originalNames.remove(uuid);
        }
    }
    
    public void startNametagUpdater() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    org.bukkit.inventory.ItemStack item = player.getInventory().getItemInMainHand();
                    AstralWeapon weapon = plugin.getWeaponManager().getWeaponFromItem(item);
                    
                    if (weapon != null) {
                        updatePlayerNametag(player, weapon);
                    } else {
                        restoreOriginalName(player);
                    }
                }
            }
        }.runTaskTimer(plugin, 20L, 20L); // Update every second
    }
}
