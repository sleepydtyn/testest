package com.astralmajestica;

import com.astralmajestica.commands.AstralCommand;
import com.astralmajestica.commands.AstralTabCompleter;
import com.astralmajestica.gui.WeaponGUI;
import com.astralmajestica.hud.HUDManager;
import com.astralmajestica.listeners.PlayerListener;
import com.astralmajestica.managers.*;
import com.astralmajestica.utils.LoggerUtil;
import com.astralmajestica.vfx.VFX;
import com.astralmajestica.vfx.VFXRegistry;
import com.astralmajestica.vfx.VFXSpawner;
import com.astralmajestica.weapons.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Main plugin class for AstralMajestica.
 * Manages plugin lifecycle, managers, and core functionality.
 */
public class AstralMajestica extends JavaPlugin {

    private static AstralMajestica instance;
    
    private WeaponManager weaponManager;
    private CooldownManager cooldownManager;
    private MarkManager markManager;
    private KeybindManager keybindManager;
    private HUDManager hudManager;
    private VFX vfx;
    private VFXRegistry vfxRegistry;
    private VFXSpawner vfxSpawner;
    private WeaponGUI weaponGUI;
    private NametagManager nametagManager;
    
    private boolean debugMode = false;
    private final Map<UUID, Long> performanceMetrics = new ConcurrentHashMap<>();
    private final Map<String, Long> operationMetrics = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        instance = this;
        
        long startTime = System.currentTimeMillis();
        
        try {
            saveDefaultConfig();
            loadConfiguration();
            
            initializeManagers();
            registerWeapons();
            registerCommands();
            registerListeners();
            
            LoggerUtil.info("AstralMajestica v" + getDescription().getVersion() + " has been enabled successfully!");
            
            long enableTime = System.currentTimeMillis() - startTime;
            LoggerUtil.performanceMetric(this, "Plugin Enable", enableTime);
            
        } catch (Exception e) {
            LoggerUtil.severe("Failed to enable AstralMajestica!", e);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        long startTime = System.currentTimeMillis();
        
        try {
            // Cancel all tasks
            getServer().getScheduler().cancelTasks(this);
            
            // Save configuration
            saveConfig();
            
            // Clear caches
            performanceMetrics.clear();
            operationMetrics.clear();
            
            LoggerUtil.info("AstralMajestica has been disabled!");
            
            long disableTime = System.currentTimeMillis() - startTime;
            LoggerUtil.performanceMetric(this, "Plugin Disable", disableTime);
            
        } catch (Exception e) {
            LoggerUtil.severe("Error during plugin disable!", e);
        }
    }

    /**
     * Load and validate plugin configuration
     */
    private void loadConfiguration() {
        FileConfiguration config = getConfig();
        
        // Load debug mode from config
        debugMode = config.getBoolean("debug", false);
        
        // Validate and set default values
        if (!config.contains("settings")) {
            config.createSection("settings");
        }
        
        if (!config.contains("settings.performance")) {
            config.createSection("settings.performance");
        }
        
        config.addDefault("settings.performance.particle-limit", 1000);
        config.addDefault("settings.performance.vfx-optimization", true);
        config.addDefault("settings.performance.passive-refresh-interval", 100);
        config.addDefault("settings.performance.idle-aura-interval", 10);
        
        config.addDefault("settings.weapons.enable-cooldowns", true);
        config.addDefault("settings.weapons.enable-passive-effects", true);
        config.addDefault("settings.weapons.enable-idle-auras", true);
        config.addDefault("settings.weapons.enable-nametags", true);
        
        config.options().copyDefaults(true);
        saveConfig();
        
        LoggerUtil.configLoad("config.yml", true);
    }

    /**
     * Initialize all plugin managers
     */
    private void initializeManagers() {
        try {
            weaponManager = new WeaponManager(this);
            cooldownManager = new CooldownManager(this);
            markManager = new MarkManager(this);
            keybindManager = new KeybindManager(this);
            hudManager = new HUDManager(this);
            vfx = new VFX(this);
            vfxRegistry = new VFXRegistry(this);
            vfxSpawner = new VFXSpawner(this, vfxRegistry);
            weaponGUI = new WeaponGUI(this);
            nametagManager = new NametagManager(this);
            
            // Load VFX configuration
            loadVFXConfiguration();
            
            LoggerUtil.info("All managers initialized successfully");
        } catch (Exception e) {
            LoggerUtil.severe("Failed to initialize managers!", e);
            throw e;
        }
    }
    
    /**
     * Load VFX configuration from vfx-config.yml
     */
    private void loadVFXConfiguration() {
        try {
            File vfxConfigFile = new File(getDataFolder(), "vfx-config.yml");
            
            // Save default VFX config if it doesn't exist
            if (!vfxConfigFile.exists()) {
                saveResource("vfx-config.yml", false);
                LoggerUtil.info("Created default vfx-config.yml");
            }
            
            // Load VFX config
            FileConfiguration vfxConfig = YamlConfiguration.loadConfiguration(vfxConfigFile);
            
            // Merge VFX config into main config for registry to access
            getConfig().set("vfx", vfxConfig.getConfigurationSection("vfx"));
            
            // Load VFX definitions into registry
            vfxRegistry.loadFromConfig();
            
            LoggerUtil.info("VFX configuration loaded: " + vfxRegistry.getEffectCount() + " effects, " + 
                          vfxRegistry.getWeaponMappingCount() + " weapon mappings");
        } catch (Exception e) {
            LoggerUtil.severe("Failed to load VFX configuration!", e);
        }
    }

    /**
     * Register all weapons with the weapon manager
     */
    private void registerWeapons() {
        try {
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
            
            LoggerUtil.info("Registered " + weaponManager.getWeaponCount() + " weapons");
        } catch (Exception e) {
            LoggerUtil.severe("Failed to register weapons!", e);
            throw e;
        }
    }

    /**
     * Register plugin commands
     */
    private void registerCommands() {
        try {
            getCommand("astral").setExecutor(new AstralCommand(this));
            getCommand("astral").setTabCompleter(new AstralTabCompleter());
            
            LoggerUtil.info("Commands registered successfully");
        } catch (Exception e) {
            LoggerUtil.severe("Failed to register commands!", e);
            throw e;
        }
    }

    /**
     * Register event listeners and start scheduled tasks
     */
    private void registerListeners() {
        try {
            getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
            
            // Start nametag updater if enabled
            if (getConfig().getBoolean("settings.weapons.enable-nametags", true)) {
                nametagManager.startNametagUpdater();
            }
            
            // Schedule passive effect refresh
            long passiveInterval = getConfig().getLong("settings.performance.passive-refresh-interval", 100);
            if (getConfig().getBoolean("settings.weapons.enable-passive-effects", true)) {
                getServer().getScheduler().runTaskTimer(this, () -> {
                    try {
                        for (org.bukkit.entity.Player player : getServer().getOnlinePlayers()) {
                            org.bukkit.inventory.ItemStack item = player.getInventory().getItemInMainHand();
                            AstralWeapon weapon = weaponManager.getWeaponFromItem(item);
                            if (weapon != null) {
                                weapon.applyPassive(player, true);
                            }
                        }
                    } catch (Exception e) {
                        LoggerUtil.severe("Error in passive effect refresh!", e);
                    }
                }, passiveInterval, passiveInterval);
            }
            
            // Schedule idle aura particles
            long auraInterval = getConfig().getLong("settings.performance.idle-aura-interval", 10);
            if (getConfig().getBoolean("settings.weapons.enable-idle-auras", true)) {
                getServer().getScheduler().runTaskTimer(this, () -> {
                    try {
                        for (org.bukkit.entity.Player player : getServer().getOnlinePlayers()) {
                            org.bukkit.inventory.ItemStack item = player.getInventory().getItemInMainHand();
                            AstralWeapon weapon = weaponManager.getWeaponFromItem(item);
                            if (weapon != null) {
                                weapon.spawnIdleAura(player);
                            }
                        }
                    } catch (Exception e) {
                        LoggerUtil.severe("Error in idle aura refresh!", e);
                    }
                }, auraInterval, auraInterval);
            }
            
            LoggerUtil.info("Listeners registered successfully");
        } catch (Exception e) {
            LoggerUtil.severe("Failed to register listeners!", e);
            throw e;
        }
    }

    /**
     * Reload plugin configuration
     */
    public void reloadPlugin() {
        try {
            reloadConfig();
            loadConfiguration();
            LoggerUtil.info("Plugin configuration reloaded successfully");
        } catch (Exception e) {
            LoggerUtil.severe("Failed to reload configuration!", e);
        }
    }

    /**
     * Get the singleton instance of the plugin
     * @return The plugin instance
     */
    public static AstralMajestica getInstance() {
        return instance;
    }

    /**
     * Check if debug mode is enabled
     * @return true if debug mode is enabled
     */
    public boolean isDebugMode() {
        return debugMode;
    }

    /**
     * Set debug mode
     * @param debugMode Whether to enable debug mode
     */
    public void setDebugMode(boolean debugMode) {
        this.debugMode = debugMode;
        getConfig().set("debug", debugMode);
        saveConfig();
        LoggerUtil.info("Debug mode set to: " + debugMode);
    }

    /**
     * Record a performance metric for a player
     * @param playerUuid The player UUID
     * @param operation The operation performed
     * @param durationMs The duration in milliseconds
     */
    public void recordPerformanceMetric(UUID playerUuid, String operation, long durationMs) {
        performanceMetrics.put(playerUuid, durationMs);
        operationMetrics.put(operation, durationMs);
        
        if (debugMode && durationMs > 50) {
            LoggerUtil.performanceMetric(this, operation + " (slow)", durationMs);
        }
    }

    /**
     * Get performance metrics for a player
     * @param playerUuid The player UUID
     * @return The last recorded duration in milliseconds
     */
    public Long getPlayerPerformanceMetric(UUID playerUuid) {
        return performanceMetrics.get(playerUuid);
    }

    /**
     * Get performance metrics for an operation
     * @param operation The operation name
     * @return The last recorded duration in milliseconds
     */
    public Long getOperationPerformanceMetric(String operation) {
        return operationMetrics.get(operation);
    }

    /**
     * Clear performance metrics
     */
    public void clearPerformanceMetrics() {
        performanceMetrics.clear();
        operationMetrics.clear();
        LoggerUtil.debug(this, "Performance metrics cleared");
    }

    /**
     * Get the weapon manager
     * @return The weapon manager instance
     */
    public WeaponManager getWeaponManager() {
        return weaponManager;
    }

    /**
     * Get the cooldown manager
     * @return The cooldown manager instance
     */
    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    /**
     * Get the mark manager
     * @return The mark manager instance
     */
    public MarkManager getMarkManager() {
        return markManager;
    }

    /**
     * Get the keybind manager
     * @return The keybind manager instance
     */
    public KeybindManager getKeybindManager() {
        return keybindManager;
    }

    /**
     * Get the HUD manager
     * @return The HUD manager instance
     */
    public HUDManager getHudManager() {
        return hudManager;
    }

    /**
     * Get the VFX manager
     * @return The VFX manager instance
     */
    public VFX getVFX() {
        return vfx;
    }

    /**
     * Get the weapon GUI
     * @return The weapon GUI instance
     */
    public WeaponGUI getWeaponGUI() {
        return weaponGUI;
    }

    /**
     * Get the nametag manager
     * @return The nametag manager instance
     */
    public NametagManager getNametagManager() {
        return nametagManager;
    }
    
    /**
     * Get the VFX registry
     * @return The VFX registry instance
     */
    public VFXRegistry getVFXRegistry() {
        return vfxRegistry;
    }
    
    /**
     * Get the VFX spawner
     * @return The VFX spawner instance
     */
    public VFXSpawner getVFXSpawner() {
        return vfxSpawner;
    }
}

