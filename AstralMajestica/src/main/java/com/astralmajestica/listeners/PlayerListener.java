package com.astralmajestica.listeners;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.gui.AbilityGUI;
import com.astralmajestica.gui.WeaponGUI;
import com.astralmajestica.managers.KeybindManager;
import com.astralmajestica.weapons.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;

public class PlayerListener implements Listener {

    private final AstralMajestica plugin;
    private final WeaponGUI weaponGUI;
    private final AbilityGUI abilityGUI;

    public PlayerListener(AstralMajestica plugin) {
        this.plugin = plugin;
        this.weaponGUI = new WeaponGUI(plugin);
        this.abilityGUI = new AbilityGUI(plugin);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        
        AstralWeapon weapon = plugin.getWeaponManager().getWeaponFromItem(item);
        if (weapon == null) return;

        boolean isSpearOrTrident = weapon instanceof DivineJustice || weapon instanceof Sunbreak || weapon instanceof OceansRage;
        
        KeybindManager.KeybindConfig config = plugin.getKeybindManager().getKeybindConfig(player);
        
        int abilityIndex = -1;
        
        if (isSpearOrTrident) {
            if (player.isSneaking() && event.getAction().toString().contains("LEFT_CLICK")) {
                abilityIndex = config.getCrouchLeftClick();
            } else if (player.isSneaking() && event.getAction().toString().contains("RIGHT_CLICK")) {
                abilityIndex = config.getCrouchRightClick();
            }
        } else {
            if (!player.isSneaking() && event.getAction().toString().contains("LEFT_CLICK")) {
                abilityIndex = config.getLeftClick();
            } else if (player.isSneaking() && event.getAction().toString().contains("LEFT_CLICK")) {
                abilityIndex = config.getCrouchLeftClick();
            } else if (player.isSneaking() && event.getAction().toString().contains("RIGHT_CLICK")) {
                abilityIndex = config.getCrouchRightClick();
            }
        }
        
        if (abilityIndex >= 0 && abilityIndex < weapon.getAbilityCount()) {
            weapon.useAbility(player, abilityIndex);
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        
        Player player = (Player) event.getDamager();
        ItemStack item = player.getInventory().getItemInMainHand();
        
        AstralWeapon weapon = plugin.getWeaponManager().getWeaponFromItem(item);
        if (weapon == null) return;

        Entity target = event.getEntity();
        
        if (weapon instanceof DashMace) {
            ((DashMace) weapon).onHit(player, target);
        } else if (weapon instanceof EdgeOfAstralPlane) {
            ((EdgeOfAstralPlane) weapon).onHit(player, target);
        } else if (weapon instanceof AbominableGreatSaber) {
            ((AbominableGreatSaber) weapon).onHit(player, target);
        } else if (weapon instanceof DivineAxeRhitta) {
            ((DivineAxeRhitta) weapon).onHit(player, target);
        } else if (weapon instanceof MysticalSpellblade) {
            ((MysticalSpellblade) weapon).onHit(player, target);
        } else if (weapon instanceof DemonLordsGreatAxe) {
            ((DemonLordsGreatAxe) weapon).onHit(player, target);
        } else if (weapon instanceof CreationSplitter) {
            ((CreationSplitter) weapon).onHit(player, target);
        } else if (weapon instanceof Sunbreak) {
            ((Sunbreak) weapon).onHit(player, target);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        ItemStack item = player.getInventory().getItemInMainHand();
        
        AstralWeapon weapon = plugin.getWeaponManager().getWeaponFromItem(item);
        if (weapon == null) return;

        if (weapon instanceof AbominableGreatSaber) {
            Player killer = player.getKiller();
            if (killer != null) {
                ItemStack killerItem = killer.getInventory().getItemInMainHand();
                AstralWeapon killerWeapon = plugin.getWeaponManager().getWeaponFromItem(killerItem);
                if (killerWeapon instanceof AbominableGreatSaber) {
                    ((AbominableGreatSaber) killerWeapon).onKill(killer);
                }
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        
        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        
        if (title.equals("§6§l✦ Astral Weapons ✦")) {
            event.setCancelled(true);
            
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || !clicked.hasItemMeta()) return;
            
            AstralWeapon weapon = plugin.getWeaponManager().getWeaponFromItem(clicked);
            if (weapon != null) {
                player.getInventory().addItem(weapon.getItemStack());
                player.closeInventory();
            }
        }
        
        if (title.equals("§6§l✦ Ability Configuration ✦")) {
            event.setCancelled(true);
            
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || !clicked.hasItemMeta()) return;
            
            AstralWeapon weapon = plugin.getWeaponManager().getWeaponInHand(player);
            if (weapon == null) return;
            
            KeybindManager.KeybindConfig config = plugin.getKeybindManager().getKeybindConfig(player);
            
            for (int i = 0; i < weapon.getAbilityCount(); i++) {
                if (clicked.getItemMeta().displayName().toString().contains(weapon.getAbilityName(i))) {
                    config.cycleKeybinds();
                    abilityGUI.openAbilityGUI(player);
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onPlayerItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack newItem = player.getInventory().getItem(event.getNewSlot());
        
        AstralWeapon weapon = plugin.getWeaponManager().getWeaponFromItem(newItem);
        
        if (weapon != null) {
            plugin.getHudManager().showHUD(player, weapon);
            weapon.applyPassive(player);
        } else {
            plugin.getHudManager().hideHUD(player);
        }
    }
}
