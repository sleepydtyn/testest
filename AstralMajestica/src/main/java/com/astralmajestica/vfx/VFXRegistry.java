package com.astralmajestica.vfx;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.utils.LoggerUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry for VFX effect definitions.
 * Manages loading, storing, and retrieving VFX definitions from configuration.
 * Provides deterministic resolution of VFX effects for weapons and abilities.
 */
public class VFXRegistry {
    
    private final AstralMajestica plugin;
    private final Map<String, VFXEffectDefinition> effectDefinitions;
    private final Map<String, Map<String, VFXEffectDefinition>> weaponVFX;
    
    /**
     * Constructor for VFXRegistry
     * @param plugin The plugin instance
     */
    public VFXRegistry(AstralMajestica plugin) {
        this.plugin = plugin;
        this.effectDefinitions = new HashMap<>();
        this.weaponVFX = new HashMap<>();
        
        LoggerUtil.debug(plugin, "VFXRegistry initialized");
    }
    
    /**
     * Load VFX definitions from configuration
     */
    public void loadFromConfig() {
        FileConfiguration config = plugin.getConfig();
        
        ConfigurationSection vfxSection = config.getConfigurationSection("vfx");
        if (vfxSection == null) {
            LoggerUtil.warn("No VFX configuration found in config.yml");
            return;
        }
        
        // Load global effect definitions
        ConfigurationSection effectsSection = vfxSection.getConfigurationSection("effects");
        if (effectsSection != null) {
            for (String effectId : effectsSection.getKeys(false)) {
                ConfigurationSection effectConfig = effectsSection.getConfigurationSection(effectId);
                VFXEffectDefinition definition = loadEffectDefinition(effectId, effectConfig);
                if (definition != null) {
                    effectDefinitions.put(effectId, definition);
                    LoggerUtil.debug(plugin, "Loaded VFX effect: " + effectId);
                }
            }
        }
        
        // Load weapon-specific VFX mappings
        ConfigurationSection weaponsSection = vfxSection.getConfigurationSection("weapons");
        if (weaponsSection != null) {
            for (String weaponName : weaponsSection.getKeys(false)) {
                ConfigurationSection weaponConfig = weaponsSection.getConfigurationSection(weaponName);
                Map<String, VFXEffectDefinition> weaponEffects = new HashMap<>();
                
                for (String abilityName : weaponConfig.getKeys(false)) {
                    String effectId = weaponConfig.getString(abilityName);
                    VFXEffectDefinition definition = effectDefinitions.get(effectId);
                    if (definition != null) {
                        weaponEffects.put(abilityName, definition);
                        LoggerUtil.debug(plugin, "Mapped VFX: " + weaponName + "." + abilityName + " -> " + effectId);
                    } else {
                        LoggerUtil.warn("VFX effect not found: " + effectId + " for " + weaponName + "." + abilityName);
                    }
                }
                
                weaponVFX.put(weaponName, weaponEffects);
            }
        }
        
        LoggerUtil.info("Loaded " + effectDefinitions.size() + " VFX effect definitions");
        LoggerUtil.info("Loaded VFX mappings for " + weaponVFX.size() + " weapons");
    }
    
    /**
     * Load a single effect definition from configuration
     * @param effectId The effect ID
     * @param config The configuration section
     * @return The effect definition, or null if invalid
     */
    private VFXEffectDefinition loadEffectDefinition(String effectId, ConfigurationSection config) {
        try {
            String effectType = config.getString("effect_type", "burst");
            
            VFXEffectDefinition.Builder builder = new VFXEffectDefinition.Builder(effectId, effectType);
            
            // Particle type
            String particleTypeName = config.getString("particle_type", "DUST");
            try {
                builder.particleType(org.bukkit.Particle.valueOf(particleTypeName));
            } catch (IllegalArgumentException e) {
                LoggerUtil.warn("Invalid particle type: " + particleTypeName + ", using DUST");
                builder.particleType(org.bukkit.Particle.DUST);
            }
            
            // Color
            if (config.contains("color")) {
                List<Integer> colorList = config.getIntegerList("color");
                if (colorList.size() >= 3) {
                    builder.color(org.bukkit.Color.fromRGB(colorList.get(0), colorList.get(1), colorList.get(2)));
                }
            }
            
            // Timing
            builder.duration(config.getInt("duration", 20));
            builder.delay(config.getInt("delay", 0));
            builder.interval(config.getInt("interval", 1));
            
            // Attachment point
            String attachmentPointName = config.getString("attachment_point", "WEAPON");
            try {
                builder.attachmentPoint(VFXEffectDefinition.AttachmentPoint.valueOf(attachmentPointName));
            } catch (IllegalArgumentException e) {
                LoggerUtil.warn("Invalid attachment point: " + attachmentPointName + ", using WEAPON");
                builder.attachmentPoint(VFXEffectDefinition.AttachmentPoint.WEAPON);
            }
            
            // Offset
            if (config.contains("offset")) {
                List<Double> offsetList = config.getDoubleList("offset");
                if (offsetList.size() >= 3) {
                    builder.offset(offsetList.get(0), offsetList.get(1), offsetList.get(2));
                }
            }
            
            builder.heightOffset(config.getDouble("height_offset", 0.0));
            
            // Scale
            builder.scale(config.getDouble("scale", 1.0));
            builder.radius(config.getDouble("radius", 1.0));
            builder.length(config.getDouble("length", 1.0));
            
            // Direction
            if (config.contains("direction")) {
                List<Double> directionList = config.getDoubleList("direction");
                if (directionList.size() >= 3) {
                    builder.direction(directionList.get(0), directionList.get(1), directionList.get(2));
                }
            }
            
            builder.rotationSpeed(config.getDouble("rotation_speed", 0.0));
            
            // Intensity
            builder.particleCount(config.getInt("particle_count", 10));
            builder.particleSize(config.getDouble("particle_size", 1.0));
            builder.density(config.getDouble("density", 1.0));
            
            // Trigger condition
            String triggerConditionName = config.getString("trigger_condition", "ON_ATTACK");
            try {
                builder.triggerCondition(VFXEffectDefinition.TriggerCondition.valueOf(triggerConditionName));
            } catch (IllegalArgumentException e) {
                LoggerUtil.warn("Invalid trigger condition: " + triggerConditionName + ", using ON_ATTACK");
                builder.triggerCondition(VFXEffectDefinition.TriggerCondition.ON_ATTACK);
            }
            
            builder.loop(config.getBoolean("loop", false));
            
            return builder.build();
        } catch (Exception e) {
            LoggerUtil.severe("Error loading VFX effect definition: " + effectId, e);
            return null;
        }
    }
    
    /**
     * Get a VFX effect definition by ID
     * @param effectId The effect ID
     * @return The effect definition, or null if not found
     */
    public VFXEffectDefinition getEffectDefinition(String effectId) {
        return effectDefinitions.get(effectId);
    }
    
    /**
     * Get a VFX effect for a specific weapon and ability
     * @param weaponName The weapon name
     * @param abilityName The ability name
     * @return The effect definition, or null if not found
     */
    public VFXEffectDefinition getWeaponVFX(String weaponName, String abilityName) {
        Map<String, VFXEffectDefinition> effects = weaponVFX.get(weaponName);
        if (effects != null) {
            return effects.get(abilityName);
        }
        return null;
    }
    
    /**
     * Register a VFX effect definition
     * @param definition The effect definition to register
     */
    public void registerEffect(VFXEffectDefinition definition) {
        effectDefinitions.put(definition.getId(), definition);
        LoggerUtil.debug(plugin, "Registered VFX effect: " + definition.getId());
    }
    
    /**
     * Map a VFX effect to a weapon ability
     * @param weaponName The weapon name
     * @param abilityName The ability name
     * @param effectId The effect ID
     */
    public void mapWeaponVFX(String weaponName, String abilityName, String effectId) {
        VFXEffectDefinition definition = effectDefinitions.get(effectId);
        if (definition != null) {
            weaponVFX.computeIfAbsent(weaponName, k -> new HashMap<>())
                    .put(abilityName, definition);
            LoggerUtil.debug(plugin, "Mapped VFX: " + weaponName + "." + abilityName + " -> " + effectId);
        } else {
            LoggerUtil.warn("Cannot map VFX: effect not found: " + effectId);
        }
    }
    
    /**
     * Check if a weapon has VFX mapped for an ability
     * @param weaponName The weapon name
     * @param abilityName The ability name
     * @return true if VFX is mapped
     */
    public boolean hasWeaponVFX(String weaponName, String abilityName) {
        Map<String, VFXEffectDefinition> effects = weaponVFX.get(weaponName);
        return effects != null && effects.containsKey(abilityName);
    }
    
    /**
     * Get all effect definitions
     * @return Map of all effect definitions
     */
    public Map<String, VFXEffectDefinition> getAllEffectDefinitions() {
        return new HashMap<>(effectDefinitions);
    }
    
    /**
     * Get all weapon VFX mappings
     * @return Map of all weapon VFX mappings
     */
    public Map<String, Map<String, VFXEffectDefinition>> getAllWeaponVFX() {
        return new HashMap<>(weaponVFX);
    }
    
    /**
     * Clear all VFX definitions and mappings
     */
    public void clear() {
        effectDefinitions.clear();
        weaponVFX.clear();
        LoggerUtil.debug(plugin, "VFXRegistry cleared");
    }
    
    /**
     * Reload VFX definitions from config
     */
    public void reload() {
        clear();
        plugin.reloadConfig();
        loadFromConfig();
        LoggerUtil.info("VFXRegistry reloaded");
    }
    
    /**
     * Get the number of registered effect definitions
     * @return The count
     */
    public int getEffectCount() {
        return effectDefinitions.size();
    }
    
    /**
     * Get the number of weapon VFX mappings
     * @return The count
     */
    public int getWeaponMappingCount() {
        return weaponVFX.size();
    }
}
