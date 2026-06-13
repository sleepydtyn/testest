package com.astralmajestica.utils;

import com.astralmajestica.AstralMajestica;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Utility class for debugging and diagnostics.
 * Provides methods for performance monitoring, system health checks, and diagnostic information.
 */
public class DiagnosticUtil {
    
    private static final Map<String, Long> operationTimings = new ConcurrentHashMap<>();
    private static final Map<UUID, Map<String, Long>> playerTimings = new ConcurrentHashMap<>();
    private static final Map<String, Integer> operationCounts = new ConcurrentHashMap<>();
    private static final MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
    
    /**
     * Start timing an operation
     * @param operationName The name of the operation
     */
    public static void startTiming(String operationName) {
        operationTimings.put(operationName, System.currentTimeMillis());
    }
    
    /**
     * End timing an operation and log the duration
     * @param plugin The plugin instance
     * @param operationName The name of the operation
     */
    public static void endTiming(AstralMajestica plugin, String operationName) {
        Long startTime = operationTimings.remove(operationName);
        if (startTime != null) {
            long duration = System.currentTimeMillis() - startTime;
            LoggerUtil.performanceMetric(plugin, operationName, duration);
            
            // Track slow operations
            if (duration > 50) {
                LoggerUtil.warn("Slow operation detected: " + operationName + " took " + duration + "ms");
            }
        }
    }
    
    /**
     * Start timing an operation for a specific player
     * @param player The player
     * @param operationName The name of the operation
     */
    public static void startPlayerTiming(Player player, String operationName) {
        UUID playerUuid = player.getUniqueId();
        playerTimings.computeIfAbsent(playerUuid, k -> new ConcurrentHashMap<>())
                    .put(operationName, System.currentTimeMillis());
    }
    
    /**
     * End timing an operation for a specific player and log the duration
     * @param plugin The plugin instance
     * @param player The player
     * @param operationName The name of the operation
     */
    public static void endPlayerTiming(AstralMajestica plugin, Player player, String operationName) {
        UUID playerUuid = player.getUniqueId();
        Map<String, Long> timings = playerTimings.get(playerUuid);
        if (timings != null) {
            Long startTime = timings.remove(operationName);
            if (startTime != null) {
                long duration = System.currentTimeMillis() - startTime;
                LoggerUtil.performanceMetric(plugin, operationName + " (player: " + player.getName() + ")", duration);
                
                // Track slow operations
                if (duration > 50) {
                    LoggerUtil.warn("Slow operation detected for " + player.getName() + ": " + operationName + " took " + duration + "ms");
                }
            }
        }
    }
    
    /**
     * Increment the count for an operation
     * @param operationName The name of the operation
     */
    public static void incrementOperationCount(String operationName) {
        operationCounts.merge(operationName, 1, Integer::sum);
    }
    
    /**
     * Get the count for an operation
     * @param operationName The name of the operation
     * @return The operation count
     */
    public static int getOperationCount(String operationName) {
        return operationCounts.getOrDefault(operationName, 0);
    }
    
    /**
     * Reset operation counts
     */
    public static void resetOperationCounts() {
        operationCounts.clear();
        LoggerUtil.info("Operation counts reset");
    }
    
    /**
     * Get current memory usage information
     * @return Map containing memory usage statistics
     */
    public static Map<String, Long> getMemoryUsage() {
        Map<String, Long> memoryInfo = new HashMap<>();
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        MemoryUsage nonHeapUsage = memoryBean.getNonHeapMemoryUsage();
        
        memoryInfo.put("heap_used", heapUsage.getUsed());
        memoryInfo.put("heap_max", heapUsage.getMax());
        memoryInfo.put("heap_committed", heapUsage.getCommitted());
        memoryInfo.put("non_heap_used", nonHeapUsage.getUsed());
        memoryInfo.put("non_heap_max", nonHeapUsage.getMax());
        
        return memoryInfo;
    }
    
    /**
     * Log current memory usage
     * @param plugin The plugin instance
     */
    public static void logMemoryUsage(AstralMajestica plugin) {
        Map<String, Long> memoryInfo = getMemoryUsage();
        long heapUsedMB = memoryInfo.get("heap_used") / (1024 * 1024);
        long heapMaxMB = memoryInfo.get("heap_max") / (1024 * 1024);
        long heapUsagePercent = (heapUsedMB * 100) / heapMaxMB;
        
        LoggerUtil.info("Memory Usage: " + heapUsedMB + "MB / " + heapMaxMB + "MB (" + heapUsagePercent + "%)");
        
        if (heapUsagePercent > 80) {
            LoggerUtil.warn("High memory usage detected: " + heapUsagePercent + "%");
        }
    }
    
    /**
     * Get server performance information
     * @return Map containing server performance statistics
     */
    public static Map<String, Object> getServerPerformance() {
        Map<String, Object> perfInfo = new HashMap<>();
        
        // TPS (Ticks Per Second)
        double tps = Bukkit.getServer().getTPS()[0];
        perfInfo.put("tps", tps);
        
        // Memory
        perfInfo.putAll(getMemoryUsage());
        
        // Entity count
        int entityCount = Bukkit.getServer().getWorlds().stream()
            .mapToInt(world -> world.getEntities().size())
            .sum();
        perfInfo.put("entity_count", entityCount);
        
        // Player count
        perfInfo.put("player_count", Bukkit.getServer().getOnlinePlayers().size());
        
        // Loaded chunks
        int chunkCount = Bukkit.getServer().getWorlds().stream()
            .mapToInt(world -> world.getLoadedChunks().length)
            .sum();
        perfInfo.put("chunk_count", chunkCount);
        
        return perfInfo;
    }
    
    /**
     * Log server performance information
     * @param plugin The plugin instance
     */
    public static void logServerPerformance(AstralMajestica plugin) {
        Map<String, Object> perfInfo = getServerPerformance();
        
        double tps = (double) perfInfo.get("tps");
        LoggerUtil.info("Server TPS: " + String.format("%.2f", tps));
        
        if (tps < 18.0) {
            LoggerUtil.warn("Low TPS detected: " + String.format("%.2f", tps));
        }
        
        long heapUsedMB = (long) perfInfo.get("heap_used") / (1024 * 1024);
        long heapMaxMB = (long) perfInfo.get("heap_max") / (1024 * 1024);
        LoggerUtil.info("Memory: " + heapUsedMB + "MB / " + heapMaxMB + "MB");
        
        int entityCount = (int) perfInfo.get("entity_count");
        LoggerUtil.info("Entities: " + entityCount);
        
        int chunkCount = (int) perfInfo.get("chunk_count");
        LoggerUtil.info("Loaded Chunks: " + chunkCount);
        
        int playerCount = (int) perfInfo.get("player_count");
        LoggerUtil.info("Online Players: " + playerCount);
    }
    
    /**
     * Get plugin-specific diagnostic information
     * @param plugin The plugin instance
     * @return Map containing plugin diagnostic information
     */
    public static Map<String, Object> getPluginDiagnostics(AstralMajestica plugin) {
        Map<String, Object> diagnostics = new HashMap<>();
        
        // Plugin status
        diagnostics.put("enabled", plugin.isEnabled());
        diagnostics.put("version", plugin.getDescription().getVersion());
        
        // Manager status
        diagnostics.put("weapon_manager", plugin.getWeaponManager() != null);
        diagnostics.put("cooldown_manager", plugin.getCooldownManager() != null);
        diagnostics.put("mark_manager", plugin.getMarkManager() != null);
        diagnostics.put("keybind_manager", plugin.getKeybindManager() != null);
        diagnostics.put("hud_manager", plugin.getHudManager() != null);
        diagnostics.put("nametag_manager", plugin.getNametagManager() != null);
        
        // Weapon count
        diagnostics.put("weapon_count", plugin.getWeaponManager().getWeaponCount());
        
        // Debug mode
        diagnostics.put("debug_mode", plugin.isDebugMode());
        
        // Configuration
        diagnostics.put("particle_limit", plugin.getConfig().getInt("settings.performance.particle-limit", 1000));
        diagnostics.put("vfx_optimization", plugin.getConfig().getBoolean("settings.performance.vfx-optimization", true));
        
        return diagnostics;
    }
    
    /**
     * Log plugin diagnostic information
     * @param plugin The plugin instance
     */
    public static void logPluginDiagnostics(AstralMajestica plugin) {
        Map<String, Object> diagnostics = getPluginDiagnostics(plugin);
        
        LoggerUtil.info("=== AstralMajestica Diagnostics ===");
        LoggerUtil.info("Version: " + diagnostics.get("version"));
        LoggerUtil.info("Enabled: " + diagnostics.get("enabled"));
        LoggerUtil.info("Debug Mode: " + diagnostics.get("debug_mode"));
        LoggerUtil.info("Weapon Count: " + diagnostics.get("weapon_count"));
        LoggerUtil.info("Particle Limit: " + diagnostics.get("particle_limit"));
        LoggerUtil.info("VFX Optimization: " + diagnostics.get("vfx_optimization"));
        LoggerUtil.info("================================");
    }
    
    /**
     * Run a comprehensive health check
     * @param plugin The plugin instance
     * @return true if all checks pass
     */
    public static boolean runHealthCheck(AstralMajestica plugin) {
        LoggerUtil.info("Running health check...");
        
        boolean healthy = true;
        
        // Check plugin status
        if (!plugin.isEnabled()) {
            LoggerUtil.severe("Plugin is not enabled!");
            healthy = false;
        }
        
        // Check managers
        if (plugin.getWeaponManager() == null) {
            LoggerUtil.severe("WeaponManager is null!");
            healthy = false;
        }
        
        if (plugin.getCooldownManager() == null) {
            LoggerUtil.severe("CooldownManager is null!");
            healthy = false;
        }
        
        if (plugin.getMarkManager() == null) {
            LoggerUtil.severe("MarkManager is null!");
            healthy = false;
        }
        
        // Check server performance
        double tps = Bukkit.getServer().getTPS()[0];
        if (tps < 15.0) {
            LoggerUtil.warn("Server TPS is low: " + String.format("%.2f", tps));
            healthy = false;
        }
        
        // Check memory
        Map<String, Long> memoryInfo = getMemoryUsage();
        long heapUsedMB = memoryInfo.get("heap_used") / (1024 * 1024);
        long heapMaxMB = memoryInfo.get("heap_max") / (1024 * 1024);
        long heapUsagePercent = (heapUsedMB * 100) / heapMaxMB;
        
        if (heapUsagePercent > 90) {
            LoggerUtil.warn("Memory usage is critical: " + heapUsagePercent + "%");
            healthy = false;
        }
        
        if (healthy) {
            LoggerUtil.info("Health check passed - all systems operational");
        } else {
            LoggerUtil.warn("Health check failed - some issues detected");
        }
        
        return healthy;
    }
    
    /**
     * Get a diagnostic report string
     * @param plugin The plugin instance
     * @return The diagnostic report
     */
    public static String getDiagnosticReport(AstralMajestica plugin) {
        StringBuilder report = new StringBuilder();
        
        report.append("=== AstralMajestica Diagnostic Report ===\n");
        report.append("Version: ").append(plugin.getDescription().getVersion()).append("\n");
        report.append("Enabled: ").append(plugin.isEnabled()).append("\n");
        report.append("Debug Mode: ").append(plugin.isDebugMode()).append("\n");
        
        // Server performance
        Map<String, Object> perfInfo = getServerPerformance();
        report.append("\n--- Server Performance ---\n");
        report.append("TPS: ").append(String.format("%.2f", perfInfo.get("tps"))).append("\n");
        
        long heapUsedMB = (long) perfInfo.get("heap_used") / (1024 * 1024);
        long heapMaxMB = (long) perfInfo.get("heap_max") / (1024 * 1024);
        report.append("Memory: ").append(heapUsedMB).append("MB / ").append(heapMaxMB).append("MB\n");
        report.append("Entities: ").append(perfInfo.get("entity_count")).append("\n");
        report.append("Chunks: ").append(perfInfo.get("chunk_count")).append("\n");
        report.append("Players: ").append(perfInfo.get("player_count")).append("\n");
        
        // Plugin stats
        report.append("\n--- Plugin Statistics ---\n");
        report.append("Weapons: ").append(plugin.getWeaponManager().getWeaponCount()).append("\n");
        
        // Operation counts
        report.append("\n--- Operation Counts ---\n");
        operationCounts.forEach((op, count) -> 
            report.append(op).append(": ").append(count).append("\n"));
        
        report.append("================================\n");
        
        return report.toString();
    }
    
    /**
     * Clear all diagnostic data
     */
    public static void clearDiagnostics() {
        operationTimings.clear();
        playerTimings.clear();
        operationCounts.clear();
        LoggerUtil.info("Diagnostic data cleared");
    }
    
    /**
     * Get operation timings
     * @return Map of operation timings
     */
    public static Map<String, Long> getOperationTimings() {
        return new HashMap<>(operationTimings);
    }
    
    /**
     * Get player timings
     * @param player The player
     * @return Map of player operation timings
     */
    public static Map<String, Long> getPlayerTimings(Player player) {
        UUID playerUuid = player.getUniqueId();
        Map<String, Long> timings = playerTimings.get(playerUuid);
        return timings != null ? new HashMap<>(timings) : new HashMap<>();
    }
}
