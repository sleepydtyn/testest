package com.astralmajestica;

import com.astralmajestica.commands.AstralCommand;
import com.astralmajestica.commands.AstralTabCompleter;
import com.astralmajestica.gui.WeaponGUI;
import com.astralmajestica.hud.HUDManager;
import com.astralmajestica.listeners.PlayerListener;
import com.astralmajestica.managers.*;
import com.astralmajestica.vfx.VFX;
import com.astralmajestica.weapons.*;
import org.bukkit.plugin.java.JavaPlugin;

public class AstralMajestica extends JavaPlugin {

    private static AstralMajestica instance;
    
    private WeaponManager weaponManager;
    private CooldownManager cooldownManager;
    private MarkManager markManager;
    private KeybindManager keybindManager;
    private HUDManager hudManager;
    private VFX vfx;
    private WeaponGUI weaponGUI;

    @Override
    public void onEnable() {
        instance = this;
        
        saveDefaultConfig();
        
        initializeManagers();
        registerWeapons();
        registerCommands();
        registerListeners();
        
        getLogger().info("AstralMajestica has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("AstralMajestica has been disabled!");
    }

    private void initializeManagers() {
        weaponManager = new WeaponManager(this);
        cooldownManager = new CooldownManager(this);
        markManager = new MarkManager(this);
        keybindManager = new KeybindManager(this);
        hudManager = new HUDManager(this);
        vfx = new VFX(this);
        weaponGUI = new WeaponGUI(this);
    }

    private void registerWeapons() {
        weaponManager.registerWeapon(new TrueExcalibur(this));
        weaponManager.registerWeapon(new DivineJustice(this));
        weaponManager.registerWeapon(new DashMace(this));
        weaponManager.registerWeapon(new EdgeOfAstralPlane(this));
        weaponManager.registerWeapon(new OceansRage(this));
        weaponManager.registerWeapon(new Worldbreaker(this));
        weaponManager.registerWeapon(new AbominableGreatSaber(this));
        weaponManager.registerWeapon(new DivineAxeRhitta(this));
        weaponManager.registerWeapon(new MysticalSpellblade(this));
        weaponManager.registerWeapon(new DemonLordsGreatAxe(this));
        weaponManager.registerWeapon(new CreationSplitter(this));
        weaponManager.registerWeapon(new Sunbreak(this));
    }

    private void registerCommands() {
        getCommand("astral").setExecutor(new AstralCommand(this));
        getCommand("astral").setTabCompleter(new AstralTabCompleter());
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        
        // Schedule passive effect refresh every 2 seconds
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (org.bukkit.entity.Player player : getServer().getOnlinePlayers()) {
                org.bukkit.inventory.ItemStack item = player.getInventory().getItemInMainHand();
                AstralWeapon weapon = weaponManager.getWeaponFromItem(item);
                if (weapon != null) {
                    weapon.applyPassive(player, true); // Holding weapon - 9 seconds
                } else {
                    // Check if player has passive effects from weapons and reduce duration to 7 seconds
                    for (AstralWeapon w : weaponManager.getAllWeapons().values()) {
                        w.applyPassive(player, false); // Not holding - 7 seconds
                    }
                }
            }
        }, 40L, 40L); // 2 second delay, 2 second interval
        
        // Schedule idle aura particles every 10 ticks (0.5 seconds)
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (org.bukkit.entity.Player player : getServer().getOnlinePlayers()) {
                org.bukkit.inventory.ItemStack item = player.getInventory().getItemInMainHand();
                AstralWeapon weapon = weaponManager.getWeaponFromItem(item);
                if (weapon != null) {
                    weapon.spawnIdleAura(player);
                }
            }
        }, 10L, 10L); // 0.5 second delay, 0.5 second interval
    }

    public static AstralMajestica getInstance() {
        return instance;
    }

    public WeaponManager getWeaponManager() {
        return weaponManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public MarkManager getMarkManager() {
        return markManager;
    }

    public KeybindManager getKeybindManager() {
        return keybindManager;
    }

    public HUDManager getHudManager() {
        return hudManager;
    }

    public VFX getVFX() {
        return vfx;
    }

    public WeaponGUI getWeaponGUI() {
        return weaponGUI;
    }
}
