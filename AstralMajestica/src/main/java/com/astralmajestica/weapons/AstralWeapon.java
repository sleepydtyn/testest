package com.astralmajestica.weapons;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.managers.CooldownManager;
import com.astralmajestica.managers.MarkManager;
import com.astralmajestica.utils.LoggerUtil;
import com.astralmajestica.vfx.VFX;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Abstract base class for all Astral weapons.
 * Provides common functionality for weapon abilities, passive effects, and VFX.
 * All weapons extend this class to inherit shared behavior.
 */
public abstract class AstralWeapon {

    protected final AstralMajestica plugin;
    protected final String name;
    protected final Material material;
    protected final String symbol;
    protected final TextColor primaryColor;
    protected final TextColor secondaryColor;
    protected final Color markColor;
    protected final ItemStack itemStack;
    
    // Performance tracking
    private final ConcurrentHashMap<UUID, Long> lastAbilityUse = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Integer> abilityUseCount = new ConcurrentHashMap<>();

    /**
     * Constructor for AstralWeapon
     * @param plugin The plugin instance
     * @param name The weapon name
     * @param material The weapon material
     * @param symbol The weapon symbol
     * @param primaryColor The primary color for text
     * @param secondaryColor The secondary color for text
     * @param markColor The color for marks and particles
     */
    public AstralWeapon(AstralMajestica plugin, String name, Material material, String symbol, 
                       TextColor primaryColor, TextColor secondaryColor, Color markColor) {
        this.plugin = plugin;
        this.name = name;
        this.material = material;
        this.symbol = symbol;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        this.markColor = markColor;
        this.itemStack = createItemStack();
        
        LoggerUtil.debug(plugin, "AstralWeapon initialized: " + name);
    }

    /**
     * Creates the ItemStack for this weapon
     * @return The created ItemStack
     */
    protected ItemStack createItemStack() {
        try {
            ItemStack item = new ItemStack(material);
            ItemMeta meta = item.getItemMeta();
            meta.displayName(Component.text(name));
            meta.lore(createLore());
            item.setItemMeta(meta);
            return item;
        } catch (Exception e) {
            LoggerUtil.severe("Error creating ItemStack for weapon: " + name, e);
            return new ItemStack(material);
        }
    }

    /**
     * Creates the lore for the weapon
     * @return List of lore components
     */
    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(getAbilityLore());
        lore.add(getPassiveLore());
        return lore;
    }

    /**
     * Get the ability lore component
     * @return The ability lore
     */
    protected abstract Component getAbilityLore();
    
    /**
     * Get the passive lore component
     * @return The passive lore
     */
    protected abstract Component getPassiveLore();

    /**
     * Get the weapon name
     * @return The weapon name
     */
    public String getName() {
        return name;
    }

    /**
     * Get the weapon ItemStack
     * @return A clone of the weapon ItemStack
     */
    public ItemStack getItemStack() {
        return itemStack.clone();
    }

    /**
     * Get the weapon symbol
     * @return The weapon symbol
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * Get the primary text color
     * @return The primary color
     */
    public TextColor getPrimaryColor() {
        return primaryColor;
    }

    /**
     * Get the secondary text color
     * @return The secondary color
     */
    public TextColor getSecondaryColor() {
        return secondaryColor;
    }

    /**
     * Get the mark/particle color
     * @return The mark color
     */
    public Color getMarkColor() {
        return markColor;
    }

    /**
     * Get the number of abilities this weapon has
     * @return The ability count
     */
    public abstract int getAbilityCount();
    
    /**
     * Get the name of an ability by index
     * @param index The ability index
     * @return The ability name
     */
    public abstract String getAbilityName(int index);
    
    /**
     * Use an ability by index
     * @param player The player using the ability
     * @param abilityIndex The ability index
     */
    public abstract void useAbility(Player player, int abilityIndex);
    
    /**
     * Apply passive effects to a player
     * @param player The player to apply effects to
     */
    public void applyPassive(Player player) {
        // Default implementation - can be overridden by specific weapons
    }
    
    /**
     * Apply passive effects to a player with holding status
     * @param player The player to apply effects to
     * @param holdingWeapon Whether the player is holding the weapon
     */
    public void applyPassive(Player player, boolean holdingWeapon) {
        // Default implementation - can be overridden by specific weapons
        applyPassive(player);
    }

    /**
     * Play a sound for the player
     * @param player The player to play sound for
     * @param sound The sound to play
     * @param volume The volume
     * @param pitch The pitch
     */
    protected void playSound(Player player, Sound sound, float volume, float pitch) {
        try {
            player.playSound(player.getLocation(), sound, volume, pitch);
        } catch (Exception e) {
            LoggerUtil.severe("Error playing sound: " + sound.key().value(), e);
        }
    }

    /**
     * Deal damage to a target entity
     * @param target The target entity
     * @param damage The base damage amount
     */
    protected void dealDamage(Entity target, double damage) {
        try {
            if (target instanceof org.bukkit.entity.LivingEntity) {
                ((org.bukkit.entity.LivingEntity) target).damage(damage * 0.7);
                LoggerUtil.damageEvent(plugin, name, damage, target.getName());
            }
        } catch (Exception e) {
            LoggerUtil.severe("Error dealing damage to entity", e);
        }
    }

    /**
     * Mark a player with this weapon's mark
     * @param target The player to mark
     */
    protected void markPlayer(Player target) {
        try {
            MarkManager markManager = plugin.getMarkManager();
            markManager.markPlayer(target, markColor, 10000, name);
            LoggerUtil.debug(plugin, "Player marked: " + target.getName() + " with " + name);
        } catch (Exception e) {
            LoggerUtil.severe("Error marking player", e);
        }
    }

    /**
     * Check if an ability is on cooldown for a player
     * @param player The player to check
     * @param ability The ability name
     * @return true if on cooldown
     */
    protected boolean isOnCooldown(Player player, String ability) {
        boolean onCooldown = plugin.getCooldownManager().isOnCooldown(player, ability);
        LoggerUtil.cooldownCheck(plugin, name, ability, player.getName(), onCooldown);
        return onCooldown;
    }

    /**
     * Set a cooldown for an ability
     * @param player The player to set cooldown for
     * @param ability The ability name
     * @param cooldownMillis The cooldown duration in milliseconds
     */
    protected void setCooldown(Player player, String ability, long cooldownMillis) {
        try {
            plugin.getCooldownManager().setCooldown(player, ability, cooldownMillis);
            LoggerUtil.debug(plugin, "Cooldown set: " + ability + " for " + player.getName() + " - " + cooldownMillis + "ms");
        } catch (Exception e) {
            LoggerUtil.severe("Error setting cooldown", e);
        }
    }

    /**
     * Spawn idle aura particles around a player
     * @param player The player to spawn aura around
     */
    public void spawnIdleAura(Player player) {
        try {
            Location loc = player.getLocation().add(0, 1, 0);
            
            // Use VFXShapes for infinity sign aura unique per weapon
            try {
                com.astralmajestica.vfx.VFXShapes vfxShapes = new com.astralmajestica.vfx.VFXShapes(plugin);
                vfxShapes.createInfinityAura(player, markColor, 20);
            } catch (Exception e) {
                // Fallback to simple dust particles if VFXShapes fails
                loc.getWorld().spawnParticle(Particle.DUST, loc, 5, new Particle.DustOptions(markColor, 1.0f));
            }
        } catch (Exception e) {
            LoggerUtil.severe("Error spawning idle aura", e);
        }
    }

    /**
     * Show passive indication to a player
     * @param player The player to show indication to
     */
    protected void showPassiveIndication(Player player) {
        try {
            Location loc = player.getLocation().add(0, 1, 0);
            loc.getWorld().spawnParticle(Particle.ENCHANT, loc, 10);
            playSound(player, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.5f, 1.5f);
        } catch (Exception e) {
            LoggerUtil.severe("Error showing passive indication", e);
        }
    }

    /**
     * Get the VFX manager
     * @return The VFX manager instance
     */
    public VFX getVFX() {
        return plugin.getVFX();
    }
    
    /**
     * Validate that a player is not null
     * @param player The player to validate
     * @return true if valid
     */
    protected boolean validatePlayer(Player player) {
        if (player == null) {
            LoggerUtil.nullPointerWarning("player", "weapon ability");
            return false;
        }
        if (!player.isOnline()) {
            LoggerUtil.warn("Player is offline: " + player.getName());
            return false;
        }
        return true;
    }
    
    /**
     * Validate that a location is not null
     * @param location The location to validate
     * @return true if valid
     */
    protected boolean validateLocation(Location location) {
        if (location == null) {
            LoggerUtil.nullPointerWarning("location", "weapon ability");
            return false;
        }
        if (location.getWorld() == null) {
            LoggerUtil.warn("Location has null world");
            return false;
        }
        return true;
    }
    
    /**
     * Validate that an entity is not null
     * @param entity The entity to validate
     * @return true if valid
     */
    protected boolean validateEntity(Entity entity) {
        if (entity == null) {
            LoggerUtil.nullPointerWarning("entity", "weapon ability");
            return false;
        }
        if (!entity.isValid()) {
            LoggerUtil.warn("Entity is invalid");
            return false;
        }
        return true;
    }
    
    /**
     * Validate a damage value
     * @param damage The damage to validate
     * @return true if valid
     */
    protected boolean validateDamage(double damage) {
        if (damage < 0) {
            LoggerUtil.validationError("damage", "Damage cannot be negative");
            return false;
        }
        if (damage > 1000) {
            LoggerUtil.validationError("damage", "Damage seems too high: " + damage);
            return false;
        }
        return true;
    }
    
    /**
     * Validate a cooldown duration
     * @param cooldownMillis The cooldown in milliseconds
     * @return true if valid
     */
    protected boolean validateCooldown(long cooldownMillis) {
        if (cooldownMillis < 0) {
            LoggerUtil.validationError("cooldown", "Cooldown cannot be negative");
            return false;
        }
        if (cooldownMillis > 600000) { // 10 minutes max
            LoggerUtil.validationError("cooldown", "Cooldown seems too long: " + cooldownMillis);
            return false;
        }
        return true;
    }
    
    /**
     * Record ability usage for performance tracking
     * @param player The player using the ability
     * @param abilityIndex The ability index
     */
    protected void recordAbilityUse(Player player, int abilityIndex) {
        UUID playerUuid = player.getUniqueId();
        lastAbilityUse.put(playerUuid, System.currentTimeMillis());
        abilityUseCount.merge(playerUuid, 1, Integer::sum);
        
        LoggerUtil.abilityUsage(plugin, name, getAbilityName(abilityIndex), player.getName());
    }
    
    /**
     * Get the last ability use time for a player
     * @param player The player to check
     * @return The last use time in milliseconds, or 0 if never used
     */
    protected long getLastAbilityUse(Player player) {
        return lastAbilityUse.getOrDefault(player.getUniqueId(), 0L);
    }
    
    /**
     * Get the ability use count for a player
     * @param player The player to check
     * @return The number of times abilities were used
     */
    protected int getAbilityUseCount(Player player) {
        return abilityUseCount.getOrDefault(player.getUniqueId(), 0);
    }
    
    /**
     * Calculate a vector between two locations
     * @param from The starting location
     * @param to The ending location
     * @return The normalized direction vector
     */
    protected Vector calculateDirection(Location from, Location to) {
        try {
            return to.toVector().subtract(from.toVector()).normalize();
        } catch (Exception e) {
            LoggerUtil.severe("Error calculating direction vector", e);
            return new Vector(0, 0, 0);
        }
    }
    
    /**
     * Calculate the distance between two locations
     * @param from The starting location
     * @param to The ending location
     * @return The distance
     */
    protected double calculateDistance(Location from, Location to) {
        try {
            return from.distance(to);
        } catch (Exception e) {
            LoggerUtil.severe("Error calculating distance", e);
            return 0;
        }
    }
    
    /**
     * Apply knockback to an entity
     * @param entity The entity to knock back
     * @param direction The direction to knock back
     * @param strength The strength of the knockback
     * @param upwardForce The upward force
     */
    protected void applyKnockback(Entity entity, Vector direction, double strength, double upwardForce) {
        try {
            Vector knockback = direction.clone().normalize().multiply(strength);
            knockback.setY(upwardForce);
            entity.setVelocity(knockback);
        } catch (Exception e) {
            LoggerUtil.severe("Error applying knockback", e);
        }
    }
    
    /**
     * Check if a location is safe for teleportation
     * @param location The location to check
     * @return true if safe
     */
    protected boolean isSafeLocation(Location location) {
        try {
            if (location == null || location.getWorld() == null) {
                return false;
            }
            
            // Check if the location is not in a block
            Material blockType = location.getBlock().getType();
            if (blockType.isSolid()) {
                return false;
            }
            
            // Check if the location above is not solid
            Material aboveType = location.clone().add(0, 1, 0).getBlock().getType();
            if (aboveType.isSolid()) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            LoggerUtil.severe("Error checking safe location", e);
            return false;
        }
    }
    
    /**
     * Get nearby entities within a radius
     * @param center The center location
     * @param radius The search radius
     * @return List of nearby entities
     */
    protected List<Entity> getNearbyEntities(Location center, double radius) {
        try {
            return new ArrayList<>(center.getWorld().getNearbyEntities(center, radius, radius, radius));
        } catch (Exception e) {
            LoggerUtil.severe("Error getting nearby entities", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Filter entities by type
     * @param entities The list of entities to filter
     * @param includePlayers Whether to include players
     * @param includeMobs Whether to include mobs
     * @return Filtered list of entities
     */
    protected List<Entity> filterEntities(List<Entity> entities, boolean includePlayers, boolean includeMobs) {
        List<Entity> filtered = new ArrayList<>();
        
        for (Entity entity : entities) {
            if (entity instanceof Player && includePlayers) {
                filtered.add(entity);
            } else if (!(entity instanceof Player) && includeMobs) {
                filtered.add(entity);
            }
        }
        
        return filtered;
    }
    
    /**
     * Get the plugin instance
     * @return The plugin instance
     */
    protected AstralMajestica getPlugin() {
        return plugin;
    }
}
