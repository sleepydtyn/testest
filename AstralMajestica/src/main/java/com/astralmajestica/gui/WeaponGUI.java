package com.astralmajestica.gui;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.weapons.AstralWeapon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WeaponGUI {

    private final AstralMajestica plugin;
    private final String inventoryTitle = "§6§l✦ Astral Weapons ✦";

    public WeaponGUI(AstralMajestica plugin) {
        this.plugin = plugin;
    }

    public void openWeaponGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, inventoryTitle);

        ItemStack headerItem = createHeaderItem();
        gui.setItem(4, headerItem);

        Map<String, AstralWeapon> weapons = plugin.getWeaponManager().getAllWeapons();
        int slot = 10;

        for (AstralWeapon weapon : weapons.values()) {
            ItemStack weaponItem = weapon.getItemStack();
            ItemMeta meta = weaponItem.getItemMeta();
            
            List<Component> originalLore = meta.lore();
            if (originalLore == null) {
                originalLore = new ArrayList<>();
            }
            
            List<Component> lore = new ArrayList<>(originalLore);
            lore.add(Component.empty());
            lore.add(Component.text("✦ Click to obtain").color(TextColor.color(255, 255, 255)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
            
            meta.lore(lore);
            weaponItem.setItemMeta(meta);
            
            gui.setItem(slot, weaponItem);
            slot++;
            if (slot % 9 == 8) slot += 2;
            if (slot > 43) break;
        }

        ItemStack fillerItem = createFillerItem();
        for (int i = 0; i < 54; i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, fillerItem);
            }
        }

        player.openInventory(gui);
    }

    private ItemStack createHeaderItem() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("✦ Astral Majestica ✦")
                .color(TextColor.color(255, 215, 0))
                .decorate(net.kyori.adventure.text.format.TextDecoration.BOLD)
                .decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("Select your weapon of destiny").color(TextColor.color(200, 200, 255)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Each weapon holds unique power").color(TextColor.color(255, 182, 193)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createFillerItem() {
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.empty());
        item.setItemMeta(meta);
        return item;
    }
}
