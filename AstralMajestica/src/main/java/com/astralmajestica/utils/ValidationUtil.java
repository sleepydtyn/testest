package com.astralmajestica.utils;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Utility class for data validation and sanitization.
 * Provides methods to validate various types of data used throughout the plugin.
 */
public class ValidationUtil {
    
    /**
     * Validate that a string is not null or empty
     * @param value The string to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isNotNullOrEmpty(String value, String fieldName) {
        if (value == null) {
            LoggerUtil.nullPointerWarning(fieldName, "string validation");
            return false;
        }
        if (value.trim().isEmpty()) {
            LoggerUtil.validationError(fieldName, "String cannot be empty");
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a string is within a length range
     * @param value The string to validate
     * @param fieldName The field name for logging
     * @param minLength The minimum length
     * @param maxLength The maximum length
     * @return true if valid
     */
    public static boolean isStringLengthValid(String value, String fieldName, int minLength, int maxLength) {
        if (!isNotNullOrEmpty(value, fieldName)) {
            return false;
        }
        
        if (value.length() < minLength) {
            LoggerUtil.validationError(fieldName, "String too short: " + value.length() + " < " + minLength);
            return false;
        }
        
        if (value.length() > maxLength) {
            LoggerUtil.validationError(fieldName, "String too long: " + value.length() + " > " + maxLength);
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate that a number is within a range
     * @param value The number to validate
     * @param fieldName The field name for logging
     * @param min The minimum value (inclusive)
     * @param max The maximum value (inclusive)
     * @return true if valid
     */
    public static boolean isInRange(double value, String fieldName, double min, double max) {
        if (value < min) {
            LoggerUtil.validationError(fieldName, "Value too low: " + value + " < " + min);
            return false;
        }
        
        if (value > max) {
            LoggerUtil.validationError(fieldName, "Value too high: " + value + " > " + max);
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate that a number is positive
     * @param value The number to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isPositive(double value, String fieldName) {
        if (value <= 0) {
            LoggerUtil.validationError(fieldName, "Value must be positive: " + value);
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a number is non-negative
     * @param value The number to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isNonNegative(double value, String fieldName) {
        if (value < 0) {
            LoggerUtil.validationError(fieldName, "Value cannot be negative: " + value);
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a collection is not null or empty
     * @param collection The collection to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isNotNullOrEmpty(Collection<?> collection, String fieldName) {
        if (collection == null) {
            LoggerUtil.nullPointerWarning(fieldName, "collection validation");
            return false;
        }
        if (collection.isEmpty()) {
            LoggerUtil.validationError(fieldName, "Collection cannot be empty");
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a map is not null or empty
     * @param map The map to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isNotNullOrEmpty(Map<?, ?> map, String fieldName) {
        if (map == null) {
            LoggerUtil.nullPointerWarning(fieldName, "map validation");
            return false;
        }
        if (map.isEmpty()) {
            LoggerUtil.validationError(fieldName, "Map cannot be empty");
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a player is not null and is online
     * @param player The player to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidPlayer(Player player, String fieldName) {
        if (player == null) {
            LoggerUtil.nullPointerWarning(fieldName, "player validation");
            return false;
        }
        if (!player.isOnline()) {
            LoggerUtil.validationError(fieldName, "Player is offline: " + player.getName());
            return false;
        }
        return true;
    }
    
    /**
     * Validate that an entity is not null and is valid
     * @param entity The entity to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidEntity(Entity entity, String fieldName) {
        if (entity == null) {
            LoggerUtil.nullPointerWarning(fieldName, "entity validation");
            return false;
        }
        if (!entity.isValid()) {
            LoggerUtil.validationError(fieldName, "Entity is invalid");
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a location is not null and has a valid world
     * @param location The location to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidLocation(Location location, String fieldName) {
        if (location == null) {
            LoggerUtil.nullPointerWarning(fieldName, "location validation");
            return false;
        }
        if (location.getWorld() == null) {
            LoggerUtil.validationError(fieldName, "Location has null world");
            return false;
        }
        return true;
    }
    
    /**
     * Validate that an ItemStack is not null and has a valid type
     * @param item The ItemStack to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidItem(ItemStack item, String fieldName) {
        if (item == null) {
            LoggerUtil.nullPointerWarning(fieldName, "item validation");
            return false;
        }
        if (item.getType().isAir()) {
            LoggerUtil.validationError(fieldName, "Item cannot be air");
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a Color is not null
     * @param color The color to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidColor(Color color, String fieldName) {
        if (color == null) {
            LoggerUtil.nullPointerWarning(fieldName, "color validation");
            return false;
        }
        return true;
    }
    
    /**
     * Validate RGB color values
     * @param red The red value (0-255)
     * @param green The green value (0-255)
     * @param blue The blue value (0-255)
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidRGB(int red, int green, int blue, String fieldName) {
        if (!isInRange(red, fieldName + ".red", 0, 255)) {
            return false;
        }
        if (!isInRange(green, fieldName + ".green", 0, 255)) {
            return false;
        }
        if (!isInRange(blue, fieldName + ".blue", 0, 255)) {
            return false;
        }
        return true;
    }
    
    /**
     * Sanitize a string by removing null and trimming
     * @param value The string to sanitize
     * @return The sanitized string, or empty string if null
     */
    public static String sanitizeString(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }
    
    /**
     * Sanitize a number by clamping to a range
     * @param value The number to sanitize
     * @param min The minimum value
     * @param max The maximum value
     * @return The clamped value
     */
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
    
    /**
     * Sanitize an integer by clamping to a range
     * @param value The number to sanitize
     * @param min The minimum value
     * @param max The maximum value
     * @return The clamped value
     */
    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
    
    /**
     * Validate that a cooldown duration is reasonable
     * @param cooldownMillis The cooldown in milliseconds
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidCooldown(long cooldownMillis, String fieldName) {
        if (cooldownMillis < 0) {
            LoggerUtil.validationError(fieldName, "Cooldown cannot be negative: " + cooldownMillis);
            return false;
        }
        if (cooldownMillis > 600000) { // 10 minutes max
            LoggerUtil.validationError(fieldName, "Cooldown seems too long: " + cooldownMillis + "ms");
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a damage value is reasonable
     * @param damage The damage value
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidDamage(double damage, String fieldName) {
        if (damage < 0) {
            LoggerUtil.validationError(fieldName, "Damage cannot be negative: " + damage);
            return false;
        }
        if (damage > 1000) {
            LoggerUtil.validationError(fieldName, "Damage seems too high: " + damage);
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a radius is reasonable
     * @param radius The radius value
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidRadius(double radius, String fieldName) {
        if (radius < 0) {
            LoggerUtil.validationError(fieldName, "Radius cannot be negative: " + radius);
            return false;
        }
        if (radius > 100) {
            LoggerUtil.validationError(fieldName, "Radius seems too large: " + radius);
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a duration is reasonable
     * @param duration The duration in ticks
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidDuration(int duration, String fieldName) {
        if (duration < 0) {
            LoggerUtil.validationError(fieldName, "Duration cannot be negative: " + duration);
            return false;
        }
        if (duration > 12000) { // 10 minutes max (600 seconds * 20 ticks)
            LoggerUtil.validationError(fieldName, "Duration seems too long: " + duration + " ticks");
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a particle count is reasonable
     * @param count The particle count
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidParticleCount(int count, String fieldName) {
        if (count < 0) {
            LoggerUtil.validationError(fieldName, "Particle count cannot be negative: " + count);
            return false;
        }
        if (count > 5000) {
            LoggerUtil.validationError(fieldName, "Particle count seems too high: " + count);
            return false;
        }
        return true;
    }
    
    /**
     * Validate that an index is within bounds
     * @param index The index to validate
     * @param size The size of the collection
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isIndexValid(int index, int size, String fieldName) {
        if (index < 0) {
            LoggerUtil.validationError(fieldName, "Index cannot be negative: " + index);
            return false;
        }
        if (index >= size) {
            LoggerUtil.validationError(fieldName, "Index out of bounds: " + index + " >= " + size);
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a percentage is between 0 and 100
     * @param percentage The percentage to validate
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidPercentage(double percentage, String fieldName) {
        return isInRange(percentage, fieldName, 0, 100);
    }
    
    /**
     * Validate that a speed multiplier is reasonable
     * @param multiplier The speed multiplier
     * @param fieldName The field name for logging
     * @return true if valid
     */
    public static boolean isValidSpeedMultiplier(double multiplier, String fieldName) {
        if (multiplier < 0) {
            LoggerUtil.validationError(fieldName, "Speed multiplier cannot be negative: " + multiplier);
            return false;
        }
        if (multiplier > 10) {
            LoggerUtil.validationError(fieldName, "Speed multiplier seems too high: " + multiplier);
            return false;
        }
        return true;
    }
}
