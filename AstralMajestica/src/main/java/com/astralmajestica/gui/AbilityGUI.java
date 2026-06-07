package com.astralmajestica.gui;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.managers.KeybindManager;
import com.astralmajestica.weapons.AstralWeapon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class AbilityGUI {

    private final AstralMajestica plugin;
    private final String inventoryTitle = "§6§l✦ Ability Configuration ✦";

    public AbilityGUI(AstralMajestica plugin) {
        this.plugin = plugin;
    }

    public void openAbilityGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, 45, inventoryTitle);

        ItemStack headerItem = createHeaderItem();
        gui.setItem(4, headerItem);

        AstralWeapon weapon = plugin.getWeaponManager().getWeaponInHand(player);
        if (weapon != null) {
            ItemStack weaponInfo = createWeaponInfoItem(weapon);
            gui.setItem(13, weaponInfo);

            KeybindManager.KeybindConfig config = plugin.getKeybindManager().getKeybindConfig(player);

            for (int i = 0; i < weapon.getAbilityCount(); i++) {
                ItemStack abilityItem = createAbilityItem(weapon, i, config);
                gui.setItem(19 + i, abilityItem);
            }

            ItemStack keybindInfo = createKeybindInfoItem();
            gui.setItem(31, keybindInfo);
        } else {
            ItemStack noWeapon = createNoWeaponItem();
            gui.setItem(22, noWeapon);
        }

        ItemStack fillerItem = createFillerItem();
        for (int i = 0; i < 45; i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, fillerItem);
            }
        }

        player.openInventory(gui);
    }

    private ItemStack createHeaderItem() {
        ItemStack item = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("✦ Ability Configuration ✦")
                .color(TextColor.color(255, 215, 0))
                .decorate(net.kyori.adventure.text.format.TextDecoration.BOLD)
                .decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("Click abilities to cycle keybinds").color(TextColor.color(200, 200, 255)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createWeaponInfoItem(AstralWeapon weapon) {
        ItemStack item = weapon.getItemStack();
        ItemMeta meta = item.getItemMeta();
        
        List<Component> lore = new ArrayList<>(meta.lore());
        lore.add(Component.empty());
        lore.add(Component.text("✦ Current Weapon").color(TextColor.color(255, 255, 255)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createAbilityItem(AstralWeapon weapon, int index, KeybindManager.KeybindConfig config) {
        ItemStack item = new ItemStack(Material.BOOK);
        ItemMeta meta = item.getItemMeta();
        
        String abilityName = weapon.getAbilityName(index);
        meta.displayName(Component.text(abilityName)
                .color(weapon.getPrimaryColor())
                .decorate(net.kyori.adventure.text.format.TextDecoration.BOLD)
                .decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Current Keybind:").color(TextColor.color(255, 255, 255)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        String keybind = getKeybindString(config, index);
        lore.add(Component.text("  " + keybind).color(TextColor.color(173, 216, 230)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        lore.add(Component.empty());
        lore.add(Component.text("✦ Click to cycle keybind").color(TextColor.color(255, 182, 193)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private String getKeybindString(KeybindManager.KeybindConfig config, int abilityIndex) {
        if (config.getRightClick() == abilityIndex) return "Right Click";
        if (config.getCrouchRightClick() == abilityIndex) return "Crouch + Right Click";
        if (config.getCrouchLeftClick() == abilityIndex) return "Crouch + Left Click";
        if (config.getOffhand() == abilityIndex) return "Offhand";
        return "Unbound";
    }

    private ItemStack createKeybindInfoItem() {
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("✦ Keybind Information ✦")
                .color(TextColor.color(255, 215, 0))
                .decorate(net.kyori.adventure.text.format.TextDecoration.BOLD)
                .decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("✦ Right Click - Primary ability").color(TextColor.color(200, 200, 255)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        lore.add(Component.text("✦ Crouch + Right Click - Secondary ability").color(TextColor.color(200, 200, 255)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        lore.add(Component.text("✦ Crouch + Left Click - Tertiary ability").color(TextColor.color(200, 200, 255)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        lore.add(Component.text("✦ Offhand - Optional ability").color(TextColor.color(200, 200, 255)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createNoWeaponItem() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("✦ No Weapon Equipped ✦")
                .color(TextColor.color(255, 0, 0))
                .decorate(net.kyori.adventure.text.format.TextDecoration.BOLD)
                .decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(Component.text("Equip an Astral Weapon to configure abilities").color(TextColor.color(200, 200, 255)).decorate(net.kyori.adventure.text.format.TextDecoration.ITALIC));
        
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
