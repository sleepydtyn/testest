package com.astralmajestica.vfx;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.utils.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Performance optimization utility for VFX effects.
 * Implements particle pooling, distance culling, and other optimizations
 * to reduce server load while maintaining visual quality.
 */
public class VFXOptimizer {
    
    private final AstralMajestica plugin;
    private final Set<Player> nearbyPlayersCache = new HashSet<>();
    private final ConcurrentHashMap<String, Integer> particleCounts = new ConcurrentHashMap<>();
    private long lastCacheUpdate = 0;
    private static final long CACHE_UPDATE_INTERVAL = 1000; // 1 second
    private static final double PARTICLE_VIEW_DISTANCE = 64.0; // 64 blocks
    private static final int MAX_PARTICLES_PER_TICK = 500;
    private int particlesThisTick = 0;
    private long lastTickReset = 0;
    
    /**
     * Constructor for VFXOptimizer
     * @param plugin The plugin instance
     */
    public VFXOptimizer(AstralMajestica plugin) {
        this.plugin = plugin;
        LoggerUtil.debug(plugin, "VFXOptimizer initialized");
    }
    
    /**
     * Check if a particle should be spawned based on distance culling
     * @param location The particle location
     * @return true if particle should be spawned
     */
    public boolean shouldSpawnParticle(Location location) {
        // Check particle limit
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastTickReset > 50) { // Reset every 50ms
            particlesThisTick = 0;
            lastTickReset = currentTime;
        }
        
        if (particlesThisTick >= MAX_PARTICLES_PER_TICK) {
            return false;
        }
        
        // Check if any players are nearby
        if (!hasNearbyPlayers(location)) {
            return false;
        }
        
        particlesThisTick++;
        return true;
    }
    
    /**
     * Check if there are nearby players to a location
     * @param location The location to check
     * @return true if there are nearby players
     */
    public boolean hasNearbyPlayers(Location location) {
        // Update cache periodically
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastCacheUpdate > CACHE_UPDATE_INTERVAL) {
            updateNearbyPlayersCache(location);
            lastCacheUpdate = currentTime;
        }
        
        return !nearbyPlayersCache.isEmpty();
    }
    
    /**
     * Update the cache of nearby players
     * @param location The center location
     */
    private void updateNearbyPlayersCache(Location location) {
        nearbyPlayersCache.clear();
        
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (player.getWorld().equals(location.getWorld())) {
                double distance = player.getLocation().distance(location);
                if (distance <= PARTICLE_VIEW_DISTANCE) {
                    nearbyPlayersCache.add(player);
                }
            }
        }
    }
    
    /**
     * Get nearby players for targeted particle spawning
     * @param location The center location
     * @return Set of nearby players
     */
    public Set<Player> getNearbyPlayers(Location location) {
        Set<Player> nearby = new HashSet<>();
        
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (player.getWorld().equals(location.getWorld())) {
                double distance = player.getLocation().distance(location);
                if (distance <= PARTICLE_VIEW_DISTANCE) {
                    nearby.add(player);
                }
            }
        }
        
        return nearby;
    }
    
    /**
     * Spawn a particle with optimization checks
     * @param location The particle location
     * @param particle The particle type
     * @param count The particle count
     */
    public void spawnOptimizedParticle(Location location, Particle particle, int count) {
        if (!shouldSpawnParticle(location)) {
            return;
        }
        
        try {
            location.getWorld().spawnParticle(particle, location, count);
            incrementParticleCount(particle.name());
        } catch (Exception e) {
            LoggerUtil.severe("Error spawning optimized particle", e);
        }
    }
    
    /**
     * Spawn a particle with options and optimization checks
     * @param location The particle location
     * @param particle The particle type
     * @param count The particle count
     * @param offsetX The X offset
     * @param offsetY The Y offset
     * @param offsetZ The Z offset
     * @param speed The particle speed
     */
    public void spawnOptimizedParticle(Location location, Particle particle, int count, 
                                       double offsetX, double offsetY, double offsetZ, double speed) {
        if (!shouldSpawnParticle(location)) {
            return;
        }
        
        try {
            location.getWorld().spawnParticle(particle, location, count, offsetX, offsetY, offsetZ, speed);
            incrementParticleCount(particle.name());
        } catch (Exception e) {
            LoggerUtil.severe("Error spawning optimized particle with options", e);
        }
    }
    
    /**
     * Spawn a dust particle with options and optimization checks
     * @param location The particle location
     * @param color The dust color
     * @param count The particle count
     */
    public void spawnOptimizedDust(Location location, org.bukkit.Color color, int count) {
        if (!shouldSpawnParticle(location)) {
            return;
        }
        
        try {
            location.getWorld().spawnParticle(Particle.DUST, location, count, 
                new Particle.DustOptions(color, 1.0f));
            incrementParticleCount("DUST");
        } catch (Exception e) {
            LoggerUtil.severe("Error spawning optimized dust particle", e);
        }
    }
    
    /**
     * Spawn particles only to specific nearby players
     * @param location The particle location
     * @param particle The particle type
     * @param count The particle count
     */
    public void spawnTargetedParticle(Location location, Particle particle, int count) {
        Set<Player> nearby = getNearbyPlayers(location);
        
        if (nearby.isEmpty()) {
            return;
        }
        
        try {
            for (Player player : nearby) {
                player.spawnParticle(particle, location, count);
            }
            incrementParticleCount(particle.name());
        } catch (Exception e) {
            LoggerUtil.severe("Error spawning targeted particle", e);
        }
    }
    
    /**
     * Spawn dust particles only to specific nearby players
     * @param location The particle location
     * @param color The dust color
     * @param count The particle count
     */
    public void spawnTargetedDust(Location location, org.bukkit.Color color, int count) {
        Set<Player> nearby = getNearbyPlayers(location);
        
        if (nearby.isEmpty()) {
            return;
        }
        
        try {
            for (Player player : nearby) {
                player.spawnParticle(Particle.DUST, location, count, 
                    new Particle.DustOptions(color, 1.0f));
            }
            incrementParticleCount("DUST");
        } catch (Exception e) {
            LoggerUtil.severe("Error spawning targeted dust particle", e);
        }
    }
    
    /**
     * Increment the particle count for a type
     * @param particleName The particle type name
     */
    private void incrementParticleCount(String particleName) {
        particleCounts.merge(particleName, 1, Integer::sum);
    }
    
    /**
     * Get the particle count for a type
     * @param particleName The particle type name
     * @return The particle count
     */
    public int getParticleCount(String particleName) {
        return particleCounts.getOrDefault(particleName, 0);
    }
    
    /**
     * Get total particle count
     * @return The total particle count
     */
    public int getTotalParticleCount() {
        return particleCounts.values().stream().mapToInt(Integer::intValue).sum();
    }
    
    /**
     * Reset particle counts
     */
    public void resetParticleCounts() {
        particleCounts.clear();
        LoggerUtil.debug(plugin, "Particle counts reset");
    }
    
    /**
     * Get the current particles per tick
     * @return The particles per tick
     */
    public int getParticlesThisTick() {
        return particlesThisTick;
    }
    
    /**
     * Check if VFX optimization is enabled in config
     * @return true if enabled
     */
    public boolean isOptimizationEnabled() {
        return plugin.getConfig().getBoolean("settings.performance.vfx-optimization", true);
    }
    
    /**
     * Get the particle limit from config
     * @return The particle limit
     */
    public int getParticleLimit() {
        return plugin.getConfig().getInt("settings.performance.particle-limit", 1000);
    }
    
    /**
     * Get the particle view distance
     * @return The view distance
     */
    public double getViewDistance() {
        return PARTICLE_VIEW_DISTANCE;
    }
    
    /**
     * Optimize a vector by normalizing and clamping
     * @param vector The vector to optimize
     * @param maxLength The maximum length
     * @return The optimized vector
     */
    public Vector optimizeVector(Vector vector, double maxLength) {
        if (vector == null) {
            return new Vector(0, 0, 0);
        }
        
        double length = vector.length();
        if (length > maxLength) {
            return vector.normalize().multiply(maxLength);
        }
        
        return vector;
    }
    
    /**
     * Optimize a location by clamping to world bounds
     * @param location The location to optimize
     * @return The optimized location
     */
    public Location optimizeLocation(Location location) {
        if (location == null || location.getWorld() == null) {
            return location;
        }
        
        // Clamp Y to world bounds
        double minY = location.getWorld().getMinHeight();
        double maxY = location.getWorld().getMaxHeight();
        
        double y = Math.max(minY, Math.min(maxY, location.getY()));
        
        return new Location(location.getWorld(), location.getX(), y, location.getZ());
    }
    
    /**
     * Get performance statistics
     * @return Map containing performance statistics
     */
    public java.util.Map<String, Object> getPerformanceStats() {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        stats.put("particles_this_tick", particlesThisTick);
        stats.put("total_particles_spawned", getTotalParticleCount());
        stats.put("particle_types", particleCounts.size());
        stats.put("optimization_enabled", isOptimizationEnabled());
        stats.put("particle_limit", getParticleLimit());
        stats.put("view_distance", getViewDistance());
        stats.put("nearby_players_cached", nearbyPlayersCache.size());
        
        return stats;
    }
    
    /**
     * Log performance statistics
     */
    public void logPerformanceStats() {
        java.util.Map<String, Object> stats = getPerformanceStats();
        
        LoggerUtil.info("=== VFX Performance Stats ===");
        LoggerUtil.info("Particles this tick: " + stats.get("particles_this_tick"));
        LoggerUtil.info("Total particles spawned: " + stats.get("total_particles_spawned"));
        LoggerUtil.info("Particle types: " + stats.get("particle_types"));
        LoggerUtil.info("Optimization enabled: " + stats.get("optimization_enabled"));
        LoggerUtil.info("Particle limit: " + stats.get("particle_limit"));
        LoggerUtil.info("View distance: " + stats.get("view_distance"));
        LoggerUtil.info("Cached nearby players: " + stats.get("nearby_players_cached"));
        LoggerUtil.info("============================");
    }
}
