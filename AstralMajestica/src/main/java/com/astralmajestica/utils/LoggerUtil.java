package com.astralmajestica.utils;

import com.astralmajestica.AstralMajestica;
import org.bukkit.Bukkit;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class for comprehensive logging with different log levels and context.
 * Provides formatted logging methods for debugging, errors, warnings, and info messages.
 */
public class LoggerUtil {
    
    private static final Logger LOGGER = Bukkit.getLogger();
    private static final String PREFIX = "[AstralMajestica] ";
    
    /**
     * Log an informational message
     * @param message The message to log
     */
    public static void info(String message) {
        LOGGER.info(PREFIX + message);
    }
    
    /**
     * Log a warning message
     * @param message The warning message to log
     */
    public static void warn(String message) {
        LOGGER.warning(PREFIX + message);
    }
    
    /**
     * Log a severe error message
     * @param message The error message to log
     */
    public static void severe(String message) {
        LOGGER.severe(PREFIX + message);
    }
    
    /**
     * Log a severe error message with exception
     * @param message The error message to log
     * @param throwable The exception that occurred
     */
    public static void severe(String message, Throwable throwable) {
        LOGGER.log(Level.SEVERE, PREFIX + message, throwable);
    }
    
    /**
     * Log a debug message (only if debug mode is enabled)
     * @param plugin The plugin instance
     * @param message The debug message to log
     */
    public static void debug(AstralMajestica plugin, String message) {
        if (plugin.isDebugMode()) {
            LOGGER.info(PREFIX + "[DEBUG] " + message);
        }
    }
    
    /**
     * Log a debug message with exception (only if debug mode is enabled)
     * @param plugin The plugin instance
     * @param message The debug message to log
     * @param throwable The exception that occurred
     */
    public static void debug(AstralMajestica plugin, String message, Throwable throwable) {
        if (plugin.isDebugMode()) {
            LOGGER.log(Level.INFO, PREFIX + "[DEBUG] " + message, throwable);
        }
    }
    
    /**
     * Log a method entry for debugging
     * @param plugin The plugin instance
     * @param className The class name
     * @param methodName The method name
     */
    public static void methodEntry(AstralMajestica plugin, String className, String methodName) {
        debug(plugin, "Entering " + className + "." + methodName + "()");
    }
    
    /**
     * Log a method exit for debugging
     * @param plugin The plugin instance
     * @param className The class name
     * @param methodName The method name
     */
    public static void methodExit(AstralMajestica plugin, String className, String methodName) {
        debug(plugin, "Exiting " + className + "." + methodName + "()");
    }
    
    /**
     * Log a weapon ability usage
     * @param plugin The plugin instance
     * @param weaponName The weapon name
     * @param abilityName The ability name
     * @param playerName The player name
     */
    public static void abilityUsage(AstralMajestica plugin, String weaponName, String abilityName, String playerName) {
        debug(plugin, "Ability used: " + weaponName + " - " + abilityName + " by " + playerName);
    }
    
    /**
     * Log a cooldown check
     * @param plugin The plugin instance
     * @param weaponName The weapon name
     * @param abilityName The ability name
     * @param playerName The player name
     * @param onCooldown Whether the ability is on cooldown
     */
    public static void cooldownCheck(AstralMajestica plugin, String weaponName, String abilityName, String playerName, boolean onCooldown) {
        debug(plugin, "Cooldown check: " + weaponName + " - " + abilityName + " for " + playerName + " - On cooldown: " + onCooldown);
    }
    
    /**
     * Log a VFX spawn event
     * @param plugin The plugin instance
     * @param vfxType The type of VFX
     * @param location The location where VFX spawned
     */
    public static void vfxSpawn(AstralMajestica plugin, String vfxType, String location) {
        debug(plugin, "VFX spawned: " + vfxType + " at " + location);
    }
    
    /**
     * Log a damage event
     * @param plugin The plugin instance
     * @param weaponName The weapon name
     * @param damage The damage dealt
     * @param target The target entity
     */
    public static void damageEvent(AstralMajestica plugin, String weaponName, double damage, String target) {
        debug(plugin, "Damage dealt: " + weaponName + " dealt " + damage + " to " + target);
    }
    
    /**
     * Log an error in weapon execution
     * @param weaponName The weapon name
     * @param abilityName The ability name
     * @param throwable The exception that occurred
     */
    public static void weaponError(String weaponName, String abilityName, Throwable throwable) {
        severe("Error in " + weaponName + " - " + abilityName + ": " + throwable.getMessage(), throwable);
    }
    
    /**
     * Log a configuration load event
     * @param configName The configuration name
     * @param success Whether the load was successful
     */
    public static void configLoad(String configName, boolean success) {
        if (success) {
            info("Configuration loaded successfully: " + configName);
        } else {
            warn("Failed to load configuration: " + configName);
        }
    }
    
    /**
     * Log a player event
     * @param plugin The plugin instance
     * @param eventType The type of event
     * @param playerName The player name
     */
    public static void playerEvent(AstralMajestica plugin, String eventType, String playerName) {
        debug(plugin, "Player event: " + eventType + " - " + playerName);
    }
    
    /**
     * Log a performance metric
     * @param plugin The plugin instance
     * @param operation The operation being measured
     * @param durationMs The duration in milliseconds
     */
    public static void performanceMetric(AstralMajestica plugin, String operation, long durationMs) {
        debug(plugin, "Performance: " + operation + " took " + durationMs + "ms");
    }
    
    /**
     * Log a validation error
     * @param fieldName The field that failed validation
     * @param reason The reason for validation failure
     */
    public static void validationError(String fieldName, String reason) {
        warn("Validation failed for field '" + fieldName + "': " + reason);
    }
    
    /**
     * Log a null pointer warning
     * @param fieldName The field that was null
     * @param context The context where the null was encountered
     */
    public static void nullPointerWarning(String fieldName, String context) {
        warn("Null pointer encountered: '" + fieldName + "' in " + context);
    }
}
