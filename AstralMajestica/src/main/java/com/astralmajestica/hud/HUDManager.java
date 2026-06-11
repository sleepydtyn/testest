package com.astralmajestica.hud;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.managers.CooldownManager;
import com.astralmajestica.weapons.AstralWeapon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class HUDManager {

    private final AstralMajestica plugin;
    private final Map<org.bukkit.entity.Player, HUDTask> activeHUDs;

    public HUDManager(AstralMajestica plugin) {
        this.plugin = plugin;
        this.activeHUDs = new HashMap<>();
    }

    public void showHUD(Player player, AstralWeapon weapon) {
        hideHUD(player);
        
        HUDTask task = new HUDTask(player, weapon);
        activeHUDs.put(player, task);
        task.start();
    }

    public void hideHUD(Player player) {
        HUDTask task = activeHUDs.remove(player);
        if (task != null) {
            task.stop();
        }
    }

    private class HUDTask implements Runnable {
        private final Player player;
        private final AstralWeapon weapon;
        private int taskId;

        HUDTask(Player player, AstralWeapon weapon) {
            this.player = player;
            this.weapon = weapon;
        }

        void start() {
            taskId = Bukkit.getScheduler().runTaskTimer(plugin, this, 0, 2).getTaskId();
        }

        void stop() {
            Bukkit.getScheduler().cancelTask(taskId);
            player.sendActionBar(Component.empty());
        }

        @Override
        public void run() {
            if (!player.isOnline()) {
                stop();
                return;
            }

            CooldownManager cooldownManager = plugin.getCooldownManager();
            Component hud = Component.empty();
            
            String symbol = weapon.getSymbol();
            TextColor primaryColor = weapon.getPrimaryColor();
            TextColor secondaryColor = weapon.getSecondaryColor();
            
            int abilityCount = weapon.getAbilityCount();
            
            for (int i = 0; i < abilityCount; i++) {
                String abilityName = weapon.getAbilityName(i);
                long remaining = cooldownManager.getRemainingCooldown(player, abilityName);
                
                Component abilityComponent;
                if (remaining <= 0) {
                    abilityComponent = Component.text(symbol + " Ready!")
                            .color(primaryColor)
                            .decorate(TextDecoration.BOLD)
                            .decorate(TextDecoration.ITALIC);
                } else {
                    double seconds = remaining / 1000.0;
                    abilityComponent = Component.text(symbol + " " + String.format("%.1f", seconds) + "s")
                            .color(secondaryColor)
                            .decorate(TextDecoration.BOLD)
                            .decorate(TextDecoration.ITALIC);
                }
                
                if (i > 0) {
                    hud = hud.append(Component.text(" / ").color(TextColor.color(200, 200, 200)));
                }
                
                hud = hud.append(abilityComponent);
            }
            
            player.sendActionBar(hud);
        }
    }
}
