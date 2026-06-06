package com.astralmajestica.managers;

import com.astralmajestica.AstralMajestica;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KeybindManager {

    private final AstralMajestica plugin;
    private final Map<UUID, KeybindConfig> keybindConfigs;

    public KeybindManager(AstralMajestica plugin) {
        this.plugin = plugin;
        this.keybindConfigs = new HashMap<>();
    }

    public KeybindConfig getKeybindConfig(Player player) {
        return keybindConfigs.computeIfAbsent(player.getUniqueId(), uuid -> new KeybindConfig());
    }

    public void setKeybind(Player player, String action, int abilityIndex) {
        KeybindConfig config = getKeybindConfig(player);
        config.setKeybind(action, abilityIndex);
    }

    public void resetKeybinds(Player player) {
        keybindConfigs.put(player.getUniqueId(), new KeybindConfig());
    }

    public static class KeybindConfig {
        private int leftClick = 0;
        private int crouchLeftClick = 1;
        private int crouchRightClick = 2;

        public int getLeftClick() {
            return leftClick;
        }

        public int getCrouchLeftClick() {
            return crouchLeftClick;
        }

        public int getCrouchRightClick() {
            return crouchRightClick;
        }

        public void setKeybind(String action, int abilityIndex) {
            switch (action.toLowerCase()) {
                case "leftclick":
                    leftClick = abilityIndex;
                    break;
                case "crouchleftclick":
                    crouchLeftClick = abilityIndex;
                    break;
                case "crouchrightclick":
                    crouchRightClick = abilityIndex;
                    break;
            }
        }

        public void cycleKeybinds() {
            int temp = leftClick;
            leftClick = crouchLeftClick;
            crouchLeftClick = crouchRightClick;
            crouchRightClick = temp;
        }
    }
}
