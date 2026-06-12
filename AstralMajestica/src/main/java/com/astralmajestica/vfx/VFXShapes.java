package com.astralmajestica.vfx;

import com.astralmajestica.AstralMajestica;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class VFXShapes {
    
    private final AstralMajestica plugin;
    
    public VFXShapes(AstralMajestica plugin) {
        this.plugin = plugin;
    }
    
    /**
     * Creates a chain-like grapple effect from start to end location
     */
    public void createGrappleChain(Location start, Location end, Color color, int duration) {
        Vector direction = end.toVector().subtract(start.toVector());
        double distance = start.distance(end);
        int segments = (int) (distance / 0.5);
        
        for (int i = 0; i < segments; i++) {
            final int segment = i;
            new BukkitRunnable() {
                @Override
                public void run() {
                    double progress = segment / (double) segments;
                    Location point = start.clone().add(direction.clone().multiply(progress));
                    
                    // Chain links
                    point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                        new Particle.DustOptions(color, 1.0f));
                    
                    // Add occasional chain link particles
                    if (segment % 3 == 0) {
                        Location linkPoint = point.clone().add(0, 0.2, 0);
                        linkPoint.getWorld().spawnParticle(Particle.END_ROD, linkPoint, 1);
                    }
                }
            }.runTaskLater(plugin, i);
        }
    }
    
    /**
     * Creates a smooth dash trail that follows the player
     */
    public void createDashTrail(Player player, Color color, int duration) {
        List<Location> trail = new ArrayList<>();
        
        new BukkitRunnable() {
            int ticks = 0;
            
            @Override
            public void run() {
                if (ticks >= duration) {
                    this.cancel();
                    return;
                }
                
                Location current = player.getLocation().add(0, 1, 0);
                trail.add(current.clone());
                
                // Keep trail limited to last 10 positions
                if (trail.size() > 10) {
                    trail.remove(0);
                }
                
                // Draw trail
                for (int i = 0; i < trail.size(); i++) {
                    Location point = trail.get(i);
                    double alpha = (i + 1) / (double) trail.size();
                    
                    point.getWorld().spawnParticle(Particle.DUST, point, 3, 
                        new Particle.DustOptions(color, (float) alpha));
                }
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }
    
    /**
     * Creates an infinity sign (∞) aura around the player
     */
    public void createInfinityAura(Player player, Color color, int duration) {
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
                double speed = 0.1;
                
                // Parametric equation for infinity sign (Lemniscate of Bernoulli)
                double t = ticks * speed;
                double sinT = Math.sin(t);
                double denominator = 1 + sinT * sinT;
                double x = scale * Math.cos(t) / denominator;
                double y = scale * sinT * Math.cos(t) / denominator;
                double z = scale * sinT / denominator;
                
                Location point = center.clone().add(x, y, z);
                point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                    new Particle.DustOptions(color, 0.8f));
                
                // Mirror point for 3D effect
                Location mirror = center.clone().add(x, y, -z);
                mirror.getWorld().spawnParticle(Particle.DUST, mirror, 2, 
                    new Particle.DustOptions(color, 0.8f));
                
                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }
    
    /**
     * Creates a spiral effect around a location
     */
    public void createSpiral(Location center, Color color, int duration, double radius, double height) {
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
    }
    
    /**
     * Creates a circle effect at a location
     */
    public void createCircle(Location center, Color color, double radius, int particleCount) {
        for (int i = 0; i < particleCount; i++) {
            double angle = (i / (double) particleCount) * 2 * Math.PI;
            double x = center.getX() + radius * Math.cos(angle);
            double z = center.getZ() + radius * Math.sin(angle);
            
            Location point = new Location(center.getWorld(), x, center.getY(), z);
            point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                new Particle.DustOptions(color, 1.0f));
        }
    }
    
    /**
     * Creates a line effect between two points
     */
    public void createLine(Location start, Location end, Color color, double density) {
        Vector direction = end.toVector().subtract(start.toVector());
        double distance = start.distance(end);
        int steps = (int) (distance * density);
        
        for (int i = 0; i <= steps; i++) {
            double progress = i / (double) steps;
            Location point = start.clone().add(direction.clone().multiply(progress));
            point.getWorld().spawnParticle(Particle.DUST, point, 2, 
                new Particle.DustOptions(color, 1.0f));
        }
    }
    
    /**
     * Creates a burst explosion effect
     */
    public void createBurst(Location center, Color color, int particleCount, double maxRadius) {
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
    }
}
