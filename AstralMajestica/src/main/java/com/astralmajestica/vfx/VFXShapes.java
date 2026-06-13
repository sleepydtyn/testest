package com.astralmajestica.vfx;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.utils.LoggerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

/**
 * Comprehensive VFX shapes class for creating various particle effects.
 * Provides methods for chains, trails, auras, spirals, and more.
 * All particles used are official Minecraft particles.
 */
public class VFXShapes {
    
    private final AstralMajestica plugin;
    
    /**
     * Constructor for VFXShapes
     * @param plugin The plugin instance
     */
    public VFXShapes(AstralMajestica plugin) {
        this.plugin = plugin;
        LoggerUtil.debug(plugin, "VFXShapes initialized");
    }
    
    /**
     * Creates a chain-like grapple effect from start to end location
     * @param start The starting location
     * @param end The ending location
     * @param color The color of the chain
     * @param duration The duration in ticks
     */
    public void createGrappleChain(Location start, Location end, Color color, int duration) {
        try {
            Vector direction = end.toVector().subtract(start.toVector());
            double distance = start.distance(end);
            int segments = (int) Math.max(10, distance * 2);
            
            for (int i = 0; i < segments; i++) {
                final int segment = i;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    double progress = segment / (double) segments;
                    Location point = start.clone().add(direction.clone().multiply(progress));
                    
                    // Chain links - create a visible chain effect
                    point.getWorld().spawnParticle(Particle.END_ROD, point, 1);
                    point.getWorld().spawnParticle(Particle.DUST, point, 3, 
                        new Particle.DustOptions(color, 1.0f));
                    
                    // Add chain link particles at regular intervals
                    if (segment % 2 == 0) {
                        Location linkPoint = point.clone().add(0, 0.3, 0);
                        linkPoint.getWorld().spawnParticle(Particle.END_ROD, linkPoint, 2);
                    }
                }, i);
            }
            
            LoggerUtil.vfxSpawn(plugin, "GrappleChain", start.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating grapple chain VFX", e);
        }
    }
    
    /**
     * Creates a smooth dash trail that follows the player
     * @param player The player to follow
     * @param color The color of the trail
     * @param duration The duration in ticks
     */
    public void createDashTrail(Player player, Color color, int duration) {
        try {
            new BukkitRunnable() {
                int ticks = 0;
                
                @Override
                public void run() {
                    if (ticks >= duration) {
                        this.cancel();
                        return;
                    }
                    
                    Location current = player.getLocation().add(0, 1, 0);
                    
                    // Create trail particles at current position
                    current.getWorld().spawnParticle(Particle.DUST, current, 5, 
                        new Particle.DustOptions(color, 1.0f));
                    current.getWorld().spawnParticle(Particle.CLOUD, current, 3);
                    
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);
            
            LoggerUtil.vfxSpawn(plugin, "DashTrail", player.getName());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating dash trail VFX", e);
        }
    }
    
    /**
     * Creates an infinity sign (∞) aura around the player
     * @param player The player to center the aura on
     * @param color The color of the aura
     * @param duration The duration in ticks
     */
    public void createInfinityAura(Player player, Color color, int duration) {
        try {
            new BukkitRunnable() {
                int ticks = 0;
                
                @Override
                public void run() {
                    if (ticks >= duration) {
                        this.cancel();
                        return;
                    }
                    
                    Location center = player.getLocation().add(0, 1.5, 0);
                    double scale = 1.5;
                    double speed = 0.15;
                    
                    // Parametric equation for infinity sign (Lemniscate of Bernoulli)
                    double t = ticks * speed;
                    double sinT = Math.sin(t);
                    double denominator = 1 + sinT * sinT;
                    double x = scale * Math.cos(t) / denominator;
                    double y = scale * sinT * Math.cos(t) / denominator;
                    double z = scale * sinT / denominator;
                    
                    Location point = center.clone().add(x, y, z);
                    point.getWorld().spawnParticle(Particle.DUST, point, 3, 
                        new Particle.DustOptions(color, 0.8f));
                    
                    // Mirror point for 3D effect
                    Location mirror = center.clone().add(x, y, -z);
                    mirror.getWorld().spawnParticle(Particle.DUST, mirror, 3, 
                        new Particle.DustOptions(color, 0.8f));
                    
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 2);
            
            LoggerUtil.vfxSpawn(plugin, "InfinityAura", player.getName());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating infinity aura VFX", e);
        }
    }
    
    /**
     * Creates a spiral effect around a location
     * @param center The center location
     * @param color The color of the spiral
     * @param duration The duration in ticks
     * @param radius The radius of the spiral
     * @param height The height of the spiral
     */
    public void createSpiral(Location center, Color color, int duration, double radius, double height) {
        try {
            new BukkitRunnable() {
                int ticks = 0;
                
                @Override
                public void run() {
                    if (ticks >= duration) {
                        this.cancel();
                        return;
                    }
                    
                    double angle = ticks * 0.2;
                    double y = (ticks / (double) duration) * height;
                    
                    double x = center.getX() + radius * Math.cos(angle);
                    double z = center.getZ() + radius * Math.sin(angle);
                    
                    Location point = new Location(center.getWorld(), x, center.getY() + y, z);
                    point.getWorld().spawnParticle(Particle.DUST, point, 3, 
                        new Particle.DustOptions(color, 1.0f));
                    
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);
            
            LoggerUtil.vfxSpawn(plugin, "Spiral", center.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating spiral VFX", e);
        }
    }
    
    /**
     * Creates a circle effect at a location
     * @param center The center location
     * @param color The color of the circle
     * @param radius The radius of the circle
     * @param particleCount The number of particles
     */
    public void createCircle(Location center, Color color, double radius, int particleCount) {
        try {
            for (int i = 0; i < particleCount; i++) {
                double angle = (i / (double) particleCount) * 2 * Math.PI;
                double x = center.getX() + radius * Math.cos(angle);
                double z = center.getZ() + radius * Math.sin(angle);
                
                Location point = new Location(center.getWorld(), x, center.getY(), z);
                point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                    new Particle.DustOptions(color, 1.0f));
            }
            
            LoggerUtil.vfxSpawn(plugin, "Circle", center.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating circle VFX", e);
        }
    }
    
    /**
     * Creates a line effect between two points
     * @param start The starting location
     * @param end The ending location
     * @param color The color of the line
     * @param density The particle density
     */
    public void createLine(Location start, Location end, Color color, double density) {
        try {
            Vector direction = end.toVector().subtract(start.toVector());
            double distance = start.distance(end);
            int steps = (int) (distance * density);
            
            for (int i = 0; i <= steps; i++) {
                double progress = i / (double) steps;
                Location point = start.clone().add(direction.clone().multiply(progress));
                point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                    new Particle.DustOptions(color, 1.0f));
            }
            
            LoggerUtil.vfxSpawn(plugin, "Line", start.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating line VFX", e);
        }
    }
    
    /**
     * Creates a burst explosion effect
     * @param center The center location
     * @param color The color of the burst
     * @param particleCount The number of particles
     * @param maxRadius The maximum radius of the burst
     */
    public void createBurst(Location center, Color color, int particleCount, double maxRadius) {
        try {
            for (int i = 0; i < particleCount; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double phi = Math.random() * Math.PI;
                double radius = Math.random() * maxRadius;
                
                double x = center.getX() + radius * Math.sin(phi) * Math.cos(theta);
                double y = center.getY() + radius * Math.sin(phi) * Math.sin(theta);
                double z = center.getZ() + radius * Math.cos(phi);
                
                Location point = new Location(center.getWorld(), x, y, z);
                point.getWorld().spawnParticle(Particle.DUST, point, 3, 
                    new Particle.DustOptions(color, 1.0f));
            }
            
            LoggerUtil.vfxSpawn(plugin, "Burst", center.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating burst VFX", e);
        }
    }
    
    /**
     * Creates a sphere effect around a location
     * @param center The center location
     * @param color The color of the sphere
     * @param duration The duration in ticks
     * @param radius The radius of the sphere
     */
    public void createSphere(Location center, Color color, int duration, double radius) {
        try {
            new BukkitRunnable() {
                int ticks = 0;
                
                @Override
                public void run() {
                    if (ticks >= duration) {
                        this.cancel();
                        return;
                    }
                    
                    // Create multiple points on sphere surface
                    for (int i = 0; i < 8; i++) {
                        double phi = Math.acos(-1 + (2.0 * i) / 8);
                        double theta = Math.sqrt(8 * Math.PI) * phi;
                        
                        double x = center.getX() + radius * Math.cos(theta) * Math.sin(phi);
                        double y = center.getY() + radius * Math.sin(theta) * Math.sin(phi);
                        double z = center.getZ() + radius * Math.cos(phi);
                        
                        Location point = new Location(center.getWorld(), x, y, z);
                        point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                            new Particle.DustOptions(color, 0.8f));
                    }
                    
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 2);
            
            LoggerUtil.vfxSpawn(plugin, "Sphere", center.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating sphere VFX", e);
        }
    }
    
    /**
     * Creates a wave effect from a location
     * @param center The center location
     * @param color The color of the wave
     * @param duration The duration in ticks
     * @param maxRadius The maximum radius of the wave
     */
    public void createWave(Location center, Color color, int duration, double maxRadius) {
        try {
            new BukkitRunnable() {
                int ticks = 0;
                
                @Override
                public void run() {
                    if (ticks >= duration) {
                        this.cancel();
                        return;
                    }
                    
                    double radius = (ticks / (double) duration) * maxRadius;
                    
                    // Create circle at current radius
                    for (int i = 0; i < 20; i++) {
                        double angle = (i / 20.0) * 2 * Math.PI;
                        
                        double x = center.getX() + radius * Math.cos(angle);
                        double z = center.getZ() + radius * Math.sin(angle);
                        
                        Location point = new Location(center.getWorld(), x, center.getY(), z);
                        point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                            new Particle.DustOptions(color, 1.0f));
                    }
                    
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);
            
            LoggerUtil.vfxSpawn(plugin, "Wave", center.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating wave VFX", e);
        }
    }
    
    /**
     * Creates a helix effect around a location
     * @param center The center location
     * @param color The color of the helix
     * @param duration The duration in ticks
     * @param radius The radius of the helix
     * @param height The height of the helix
     */
    public void createHelix(Location center, Color color, int duration, double radius, double height) {
        try {
            new BukkitRunnable() {
                int ticks = 0;
                
                @Override
                public void run() {
                    if (ticks >= duration) {
                        this.cancel();
                        return;
                    }
                    
                    double angle = ticks * 0.4;
                    double y = (ticks / (double) duration) * height;
                    
                    // Create double helix
                    for (int helix = 0; helix < 2; helix++) {
                        double offset = helix * Math.PI;
                        
                        double x = center.getX() + radius * Math.cos(angle + offset);
                        double z = center.getZ() + radius * Math.sin(angle + offset);
                        
                        Location point = new Location(center.getWorld(), x, center.getY() + y, z);
                        point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                            new Particle.DustOptions(color, 1.0f));
                        point.getWorld().spawnParticle(Particle.END_ROD, point, 1);
                    }
                    
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);
            
            LoggerUtil.vfxSpawn(plugin, "Helix", center.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating helix VFX", e);
        }
    }
    
    /**
     * Creates a vortex effect around a location
     * @param center The center location
     * @param color The color of the vortex
     * @param duration The duration in ticks
     * @param maxRadius The maximum radius of the vortex
     */
    public void createVortex(Location center, Color color, int duration, double maxRadius) {
        try {
            new BukkitRunnable() {
                int ticks = 0;
                
                @Override
                public void run() {
                    if (ticks >= duration) {
                        this.cancel();
                        return;
                    }
                    
                    // Create spinning particles
                    for (int i = 0; i < 12; i++) {
                        double angle = (i / 12.0) * 2 * Math.PI + (ticks * 0.2);
                        double radius = (i / 12.0) * maxRadius;
                        
                        double x = center.getX() + radius * Math.cos(angle);
                        double z = center.getZ() + radius * Math.sin(angle);
                        double y = center.getY() + (i / 12.0) * 3;
                        
                        Location point = new Location(center.getWorld(), x, y, z);
                        point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                            new Particle.DustOptions(color, 1.0f));
                        point.getWorld().spawnParticle(Particle.END_ROD, point, 1);
                    }
                    
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);
            
            LoggerUtil.vfxSpawn(plugin, "Vortex", center.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating vortex VFX", e);
        }
    }
    
    /**
     * Creates a star effect at a location
     * @param center The center location
     * @param color The color of the star
     * @param duration The duration in ticks
     * @param radius The radius of the star
     */
    public void createStar(Location center, Color color, int duration, double radius) {
        try {
            new BukkitRunnable() {
                int ticks = 0;
                
                @Override
                public void run() {
                    if (ticks >= duration) {
                        this.cancel();
                        return;
                    }
                    
                    // Create 5-pointed star
                    for (int i = 0; i < 5; i++) {
                        double angle = (i / 5.0) * 2 * Math.PI - Math.PI / 2;
                        
                        // Outer point
                        double outerX = center.getX() + radius * Math.cos(angle);
                        double outerZ = center.getZ() + radius * Math.sin(angle);
                        Location outerPoint = new Location(center.getWorld(), outerX, center.getY(), outerZ);
                        outerPoint.getWorld().spawnParticle(Particle.DUST, outerPoint, 3, 
                            new Particle.DustOptions(color, 1.0f));
                        
                        // Inner point
                        double innerRadius = radius * 0.4;
                        double innerAngle = angle + Math.PI / 5;
                        double innerX = center.getX() + innerRadius * Math.cos(innerAngle);
                        double innerZ = center.getZ() + innerRadius * Math.sin(innerAngle);
                        Location innerPoint = new Location(center.getWorld(), innerX, center.getY(), innerZ);
                        innerPoint.getWorld().spawnParticle(Particle.END_ROD, innerPoint, 2);
                    }
                    
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 2);
            
            LoggerUtil.vfxSpawn(plugin, "Star", center.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating star VFX", e);
        }
    }
    
    /**
     * Creates a ring effect around a location
     * @param center The center location
     * @param color The color of the ring
     * @param duration The duration in ticks
     * @param radius The radius of the ring
     */
    public void createRing(Location center, Color color, int duration, double radius) {
        try {
            new BukkitRunnable() {
                int ticks = 0;
                
                @Override
                public void run() {
                    if (ticks >= duration) {
                        this.cancel();
                        return;
                    }
                    
                    // Create ring with particles
                    for (int i = 0; i < 30; i++) {
                        double angle = (i / 30.0) * 2 * Math.PI;
                        
                        double x = center.getX() + radius * Math.cos(angle);
                        double z = center.getZ() + radius * Math.sin(angle);
                        
                        Location point = new Location(center.getWorld(), x, center.getY(), z);
                        point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                            new Particle.DustOptions(color, 1.0f));
                    }
                    
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);
            
            LoggerUtil.vfxSpawn(plugin, "Ring", center.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating ring VFX", e);
        }
    }
    
    /**
     * Creates a cone effect from a location
     * @param start The starting location
     * @param direction The direction of the cone
     * @param color The color of the cone
     * @param duration The duration in ticks
     * @param maxRadius The maximum radius of the cone
     * @param length The length of the cone
     */
    public void createCone(Location start, Vector direction, Color color, int duration, double maxRadius, double length) {
        try {
            Vector normalizedDirection = direction.normalize();
            
            new BukkitRunnable() {
                int ticks = 0;
                
                @Override
                public void run() {
                    if (ticks >= duration) {
                        this.cancel();
                        return;
                    }
                    
                    double progress = ticks / (double) duration;
                    double currentRadius = progress * maxRadius;
                    
                    // Create circle at current distance
                    for (int i = 0; i < 12; i++) {
                        double angle = (i / 12.0) * 2 * Math.PI;
                        
                        // Calculate point on circle
                        double offsetX = currentRadius * Math.cos(angle);
                        double offsetZ = currentRadius * Math.sin(angle);
                        
                        // Calculate position along direction
                        double distance = progress * length;
                        Location point = start.clone().add(normalizedDirection.clone().multiply(distance));
                        
                        // Add circle offset perpendicular to direction
                        Vector perpendicular1 = new Vector(-normalizedDirection.getZ(), 0, normalizedDirection.getX()).normalize();
                        Vector perpendicular2 = new Vector(
                            normalizedDirection.getY() * perpendicular1.getZ() - normalizedDirection.getZ() * perpendicular1.getY(),
                            normalizedDirection.getZ() * perpendicular1.getX() - normalizedDirection.getX() * perpendicular1.getZ(),
                            normalizedDirection.getX() * perpendicular1.getY() - normalizedDirection.getY() * perpendicular1.getX()
                        ).normalize();
                        
                        point.add(perpendicular1.clone().multiply(offsetX));
                        point.add(perpendicular2.clone().multiply(offsetZ));
                        
                        point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                            new Particle.DustOptions(color, 1.0f));
                    }
                    
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);
            
            LoggerUtil.vfxSpawn(plugin, "Cone", start.toString());
        } catch (Exception e) {
            LoggerUtil.severe("Error creating cone VFX", e);
        }
    }
}
