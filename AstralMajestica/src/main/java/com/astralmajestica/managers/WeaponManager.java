package com.astralmajestica.managers;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.weapons.AstralWeapon;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class WeaponManager {

    private final AstralMajestica plugin;
    private final Map<String, AstralWeapon> weapons;

    public WeaponManager(AstralMajestica plugin) {
        this.plugin = plugin;
        this.weapons = new HashMap<>();
    }

    public void registerWeapon(AstralWeapon weapon) {
        weapons.put(weapon.getName(), weapon);
    }

    public AstralWeapon getWeapon(String name) {
        return weapons.get(name);
    }

    public AstralWeapon getWeaponFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        
        String itemName = item.getItemMeta().displayName().toString();
        
        for (AstralWeapon weapon : weapons.values()) {
            String weaponName = weapon.getItemStack().getItemMeta().displayName().toString();
            if (itemName.equals(weaponName)) {
                return weapon;
            }
        }
        return null;
    }

    public AstralWeapon getWeaponInHand(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        return getWeaponFromItem(item);
    }

    public Map<String, AstralWeapon> getAllWeapons() {
        return new HashMap<>(weapons);
    }

    public int getWeaponCount() {
        return weapons.size();
    }
}
