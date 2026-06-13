package com.astralmajestica.vfx;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.utils.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;

/**
 * Spawner for VFX effects based on data-driven definitions.
 * Handles spawning of particles with proper attachment points, timing, and parameters.
 */
public class VFXSpawner {
    
    private final AstralMajestica plugin;
    private final VFXRegistry registry;
    private final VFXShapes shapes;
    private final VFXOptimizer optimizer;
    private final Map<String, BukkitRunnable> activeEffects;
    
    /**
     * Constructor for VFXSpawner
     * @param plugin The plugin instance
     * @param registry The VFX registry
     */
    public VFXSpawner(AstralMajestica plugin, VFXRegistry registry) {
        this.plugin = plugin;
        this.registry = registry;
        this.shapes = new VFXShapes(plugin);
        this.optimizer = new VFXOptimizer(plugin);
        this.activeEffects = new HashMap<>();
        
        LoggerUtil.debug(plugin, "VFXSpawner initialized");
    }
    
    /**
     * Spawn a VFX effect by ID
     * @param effectId The effect ID
     * @param location The spawn location
     * @return true if spawned successfully
     */
    public boolean spawnEffect(String effectId, Location location) {
        VFXEffectDefinition definition = registry.getEffectDefinition(effectId);
        if (definition == null) {
            LoggerUtil.warn("VFX effect not found: " + effectId);
            return false;
        }
        
        return spawnEffect(definition, location, null, null);
    }
    
    /**
     * Spawn a VFX effect for a weapon ability
     * @param weaponName The weapon name
     * @param abilityName The ability name
     * @param location The spawn location
     * @return true if spawned successfully
     */
    public boolean spawnWeaponVFX(String weaponName, String abilityName, Location location) {
        VFXEffectDefinition definition = registry.getWeaponVFX(weaponName, abilityName);
        if (definition == null) {
            LoggerUtil.debug(plugin, "No VFX mapped for: " + weaponName + "." + abilityName);
            return false;
        }
        
        return spawnEffect(definition, location, null, null);
    }
    
    /**
     * Spawn a VFX effect with attachment to a player
     * @param effectId The effect ID
     * @param player The player to attach to
     * @return true if spawned successfully
     */
    public boolean spawnEffectOnPlayer(String effectId, Player player) {
        VFXEffectDefinition definition = registry.getEffectDefinition(effectId);
        if (definition == null) {
            LoggerUtil.warn("VFX effect not found: " + effectId);
            return false;
        }
        
        return spawnEffect(definition, null, player, null);
    }
    
    /**
     * Spawn a VFX effect with attachment to an entity
     * @param effectId The effect ID
     * @param entity The entity to attach to
     * @return true if spawned successfully
     */
    public boolean spawnEffectOnEntity(String effectId, Entity entity) {
        VFXEffectDefinition definition = registry.getEffectDefinition(effectId);
        if (definition == null) {
            LoggerUtil.warn("VFX effect not found: " + effectId);
            return false;
        }
        
        return spawnEffect(definition, null, null, entity);
    }
    
    /**
     * Spawn a VFX effect with full parameters
     * @param definition The effect definition
     * @param location The spawn location (if not attached)
     * @param player The player to attach to (optional)
     * @param entity The entity to attach to (optional)
     * @return true if spawned successfully
     */
    public boolean spawnEffect(VFXEffectDefinition definition, Location location, Player player, Entity entity) {
        try {
            // Calculate spawn location based on attachment point
            Location spawnLocation = calculateSpawnLocation(definition, location, player, entity);
            
            if (spawnLocation == null) {
                LoggerUtil.warn("Could not calculate spawn location for VFX: " + definition.getId());
                return false;
            }
            
            // Apply offset
            spawnLocation = spawnLocation.clone().add(definition.getOffset());
            spawnLocation.add(0, definition.getHeightOffset(), 0);
            
            // Spawn based on effect type
            switch (definition.getEffectType().toLowerCase()) {
                case "grapple_chain":
                    spawnGrappleChain(definition, spawnLocation);
                    break;
                case "dash_trail":
                    spawnDashTrail(definition, player);
                    break;
                case "infinity_aura":
                    spawnInfinityAura(definition, player);
                    break;
                case "spiral":
                    spawnSpiral(definition, spawnLocation);
                    break;
                case "circle":
                    spawnCircle(definition, spawnLocation);
                    break;
                case "sphere":
                    spawnSphere(definition, spawnLocation);
                    break;
                case "wave":
                    spawnWave(definition, spawnLocation);
                    break;
                case "helix":
                    spawnHelix(definition, spawnLocation);
                    break;
                case "vortex":
                    spawnVortex(definition, spawnLocation);
                    break;
                case "star":
                    spawnStar(definition, spawnLocation);
                    break;
                case "ring":
                    spawnRing(definition, spawnLocation);
                    break;
                case "burst":
                    spawnBurst(definition, spawnLocation);
                    break;
                case "line":
                    spawnLine(definition, spawnLocation);
                    break;
                case "cone":
                    spawnCone(definition, spawnLocation);
                    break;
                default:
                    spawnGeneric(definition, spawnLocation);
                    break;
            }
            
            LoggerUtil.vfxSpawn(plugin, definition.getId(), spawnLocation.toString());
            return true;
        } catch (Exception e) {
            LoggerUtil.severe("Error spawning VFX effect: " + definition.getId(), e);
            return false;
        }
    }
    
    /**
     * Calculate spawn location based on attachment point
     * @param definition The effect definition
     * @param location The base location
     * @param player The player (optional)
     * @param entity The entity (optional)
     * @return The calculated location
     */
    private Location calculateSpawnLocation(VFXEffectDefinition definition, Location location, Player player, Entity entity) {
        switch (definition.getAttachmentPoint()) {
            case WEAPON:
                if (player != null) {
                    return player.getEyeLocation();
                }
                return location;
            case HAND:
                if (player != null) {
                    return player.getEyeLocation().clone().add(0, -0.2, 0);
                }
                return location;
            case BODY:
                if (player != null) {
                    return player.getLocation().clone().add(0, 1, 0);
                }
                if (entity != null) {
                    return entity.getLocation().clone().add(0, entity.getHeight() / 2, 0);
                }
                return location;
            case HEAD:
                if (player != null) {
                    return player.getEyeLocation();
                }
                if (entity != null) {
                    return entity.getLocation().clone().add(0, entity.getHeight(), 0);
                }
                return location;
            case FEET:
                if (player != null) {
                    return player.getLocation();
                }
                if (entity != null) {
                    return entity.getLocation();
                }
                return location;
            case GROUND:
                if (location != null) {
                    return location;
                }
                if (player != null) {
                    return player.getLocation();
                }
                if (entity != null) {
                    return entity.getLocation();
                }
                return null;
            case TARGET:
                return location;
            case PROJECTILE:
                return location;
            case CUSTOM:
                return location;
            default:
                return location;
        }
    }
    
    // Effect-specific spawn methods
    
    private void spawnGrappleChain(VFXEffectDefinition definition, Location location) {
        // Grapple chain requires start and end points
        // For now, spawn a line effect
        Location end = location.clone().add(definition.getDirection().multiply(definition.getLength()));
        shapes.createGrappleChain(location, end, definition.getColor(), definition.getDuration());
    }
    
    private void spawnDashTrail(VFXEffectDefinition definition, Player player) {
        if (player == null) return;
        shapes.createDashTrail(player, definition.getColor(), definition.getDuration());
    }
    
    private void spawnInfinityAura(VFXEffectDefinition definition, Player player) {
        if (player == null) return;
        shapes.createInfinityAura(player, definition.getColor(), definition.getDuration());
    }
    
    private void spawnSpiral(VFXEffectDefinition definition, Location location) {
        shapes.createSpiral(location, definition.getColor(), definition.getDuration(), 
                          definition.getRadius() * definition.getScale(), definition.getLength());
    }
    
    private void spawnCircle(VFXEffectDefinition definition, Location location) {
        shapes.createCircle(location, definition.getColor(), definition.getRadius() * definition.getScale(), 
                          definition.getParticleCount());
    }
    
    private void spawnSphere(VFXEffectDefinition definition, Location location) {
        shapes.createSphere(location, definition.getColor(), definition.getDuration(), 
                          definition.getRadius() * definition.getScale());
    }
    
    private void spawnWave(VFXEffectDefinition definition, Location location) {
        shapes.createWave(location, definition.getColor(), definition.getDuration(), 
                         definition.getRadius() * definition.getScale());
    }
    
    private void spawnHelix(VFXEffectDefinition definition, Location location) {
        shapes.createHelix(location, definition.getColor(), definition.getDuration(), 
                          definition.getRadius() * definition.getScale(), definition.getLength());
    }
    
    private void spawnVortex(VFXEffectDefinition definition, Location location) {
        shapes.createVortex(location, definition.getColor(), definition.getDuration(), 
                           definition.getRadius() * definition.getScale());
    }
    
    private void spawnStar(VFXEffectDefinition definition, Location location) {
        shapes.createStar(location, definition.getColor(), definition.getDuration(), 
                         definition.getRadius() * definition.getScale());
    }
    
    private void spawnRing(VFXEffectDefinition definition, Location location) {
        shapes.createRing(location, definition.getColor(), definition.getDuration(), 
                         definition.getRadius() * definition.getScale());
    }
    
    private void spawnBurst(VFXEffectDefinition definition, Location location) {
        shapes.createBurst(location, definition.getColor(), definition.getParticleCount(), 
                          definition.getRadius() * definition.getScale());
    }
    
    private void spawnLine(VFXEffectDefinition definition, Location location) {
        Location end = location.clone().add(definition.getDirection().multiply(definition.getLength()));
        shapes.createLine(location, end, definition.getColor(), definition.getDensity());
    }
    
    private void spawnCone(VFXEffectDefinition definition, Location location) {
        shapes.createCone(location, definition.getDirection(), definition.getColor(), 
                         definition.getDuration(), definition.getRadius() * definition.getScale(), 
                         definition.getLength());
    }
    
    private void spawnGeneric(VFXEffectDefinition definition, Location location) {
        // Generic particle burst
        new BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (ticks >= definition.getDuration()) {
                    this.cancel();
                    return;
                }
                
                if (optimizer.shouldSpawnParticle(location)) {
                    location.getWorld().spawnParticle(definition.getParticleType(), location, 
                                                     definition.getParticleCount());
                }
                
                ticks += definition.getInterval();
            }
        }.runTaskTimer(plugin, definition.getDelay(), definition.getInterval());
    }
    
    /**
     * Stop an active effect
     * @param effectId The effect ID
     */
    public void stopEffect(String effectId) {
        BukkitRunnable task = activeEffects.remove(effectId);
        if (task != null) {
            task.cancel();
            LoggerUtil.debug(plugin, "Stopped VFX effect: " + effectId);
        }
    }
    
    /**
     * Stop all active effects
     */
    public void stopAllEffects() {
        for (BukkitRunnable task : activeEffects.values()) {
            task.cancel();
        }
        activeEffects.clear();
        LoggerUtil.debug(plugin, "Stopped all VFX effects");
    }
    
    /**
     * Get the VFX shapes instance
     * @return The VFX shapes instance
     */
    public VFXShapes getShapes() {
        return shapes;
    }
    
    /**
     * Get the VFX optimizer instance
     * @return The VFX optimizer instance
     */
    public VFXOptimizer getOptimizer() {
        return optimizer;
    }
    
    /**
     * Get the VFX registry
     * @return The VFX registry
     */
    public VFXRegistry getRegistry() {
        return registry;
    }
}
