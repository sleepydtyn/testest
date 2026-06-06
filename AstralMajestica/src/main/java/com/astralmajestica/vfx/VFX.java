package com.astralmajestica.vfx;

import com.astralmajestica.AstralMajestica;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public class VFX {

    private final AstralMajestica plugin;

    public VFX(AstralMajestica plugin) {
        this.plugin = plugin;
    }

    // HELPER METHODS
    private Location getLocationInFront(Location loc, double distance) {
        Vector dir = loc.getDirection().normalize();
        return loc.clone().add(dir.multiply(distance));
    }

    private void spawnParticle(Location loc, Particle particle, int count, double offsetX, double offsetY, double offsetZ, double speed) {
        loc.getWorld().spawnParticle(particle, loc, count, offsetX, offsetY, offsetZ, speed);
    }

    private void spawnParticle(Location loc, Particle particle, int count) {
        loc.getWorld().spawnParticle(particle, loc, count);
    }

    private void spawnColoredParticle(Location loc, Color color, int count, double size) {
        loc.getWorld().spawnParticle(Particle.DUST, loc, count, 0, 0, 0, size, new Particle.DustOptions(color, (float) size));
    }

    // TRUE EXCALIBUR VFX (Light Blue, Blue, Dark Blue)
    public void trueExcaliburFloatingSword(Location loc, int index, int total) {
        double angle = (2 * Math.PI * index) / total;
        double radius = 2.0;
        double x = loc.getX() + radius * Math.cos(angle);
        double y = loc.getY() + 1.5 + Math.sin(angle * 2) * 0.5;
        double z = loc.getZ() + radius * Math.sin(angle);
        
        Location swordLoc = new Location(loc.getWorld(), x, y, z);
        
        Color lightBlue = Color.fromRGB(173, 216, 230);
        Color blue = Color.fromRGB(0, 0, 255);
        Color darkBlue = Color.fromRGB(0, 0, 139);
        
        spawnColoredParticle(swordLoc, lightBlue, 5, 1.0);
        spawnColoredParticle(swordLoc, blue, 3, 0.8);
        spawnColoredParticle(swordLoc, darkBlue, 2, 0.6);
    }

    public void trueExcaliburBeam(Location start, Location end) {
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double distance = start.distance(end);
        
        for (double i = 0; i <= distance; i += 0.5) {
            Location point = start.clone().add(direction.clone().multiply(i));
            
            // Spiral effect
            double spiralRadius = 0.5;
            double spiralAngle = i * 0.5;
            double sx = point.getX() + spiralRadius * Math.cos(spiralAngle);
            double sy = point.getY() + spiralRadius * Math.sin(spiralAngle);
            double sz = point.getZ() + spiralRadius * Math.sin(spiralAngle);
            
            Location spiralPoint = new Location(point.getWorld(), sx, sy, sz);
            
            Color lightBlue = Color.fromRGB(173, 216, 230);
            Color blue = Color.fromRGB(0, 0, 255);
            Color darkBlue = Color.fromRGB(0, 0, 139);
            
            spawnColoredParticle(point, lightBlue, 3, 0.8);
            spawnColoredParticle(spiralPoint, blue, 2, 0.6);
            spawnColoredParticle(spiralPoint, darkBlue, 1, 0.4);
            
            point.getWorld().spawnParticle(Particle.END_ROD, point, 1);
        }
    }

    public void trueExcaliburUltimateBeam(Location center) {
        Color lightBlue = Color.fromRGB(173, 216, 230);
        Color blue = Color.fromRGB(0, 0, 255);
        Color darkBlue = Color.fromRGB(0, 0, 139);
        
        // Omnidirectional beam
        for (int angle = 0; angle < 360; angle += 10) {
            double rad = Math.toRadians(angle);
            Vector dir = new Vector(Math.cos(rad), 0, Math.sin(rad));
            
            for (double i = 0; i < 30; i += 0.3) {
                Location point = center.clone().add(dir.clone().multiply(i));
                
                // Vertical wave
                double waveY = Math.sin(i * 0.5) * 2;
                point.setY(point.getY() + waveY);
                
                spawnColoredParticle(point, lightBlue, 2, 0.8);
                spawnColoredParticle(point, blue, 2, 0.6);
                spawnColoredParticle(point, darkBlue, 1, 0.4);
                
                point.getWorld().spawnParticle(Particle.END_ROD, point, 1);
            }
        }
        
        // Central explosion
        for (int i = 0; i < 50; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = Math.random() * 5;
            
            double x = r * Math.sin(phi) * Math.cos(theta);
            double y = r * Math.sin(phi) * Math.sin(theta);
            double z = r * Math.cos(phi);
            
            Location particleLoc = center.clone().add(x, y, z);
            spawnColoredParticle(particleLoc, lightBlue, 1, 1.0);
        }
    }

    // DIVINE JUSTICE VFX (White)
    public void divineJusticeDashTrail(Location start, Location end) {
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double distance = start.distance(end);
        
        for (double i = 0; i <= distance; i += 0.3) {
            Location point = start.clone().add(direction.clone().multiply(i));
            
            // White trail with glow
            Color white = Color.fromRGB(255, 255, 255);
            spawnColoredParticle(point, white, 5, 1.2);
            point.getWorld().spawnParticle(Particle.END_ROD, point, 2);
            point.getWorld().spawnParticle(Particle.GLOW, point, 1);
        }
    }

    public void divineJusticeSunbeam(Location start, Location end) {
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double distance = start.distance(end);
        
        for (double i = 0; i <= distance; i += 0.2) {
            Location point = start.clone().add(direction.clone().multiply(i));
            
            Color white = Color.fromRGB(255, 255, 255);
            spawnColoredParticle(point, white, 8, 1.5);
            point.getWorld().spawnParticle(Particle.END_ROD, point, 3);
            point.getWorld().spawnParticle(Particle.GLOW, point, 2);
            
            // Expanding rings
            if (i % 2 < 0.3) {
                for (int ring = 0; ring < 3; ring++) {
                    double ringRadius = ring * 0.5;
                    for (int angle = 0; angle < 360; angle += 30) {
                        double rad = Math.toRadians(angle);
                        double rx = point.getX() + ringRadius * Math.cos(rad);
                        double rz = point.getZ() + ringRadius * Math.sin(rad);
                        Location ringPoint = new Location(point.getWorld(), rx, point.getY(), rz);
                        spawnColoredParticle(ringPoint, white, 1, 0.8);
                    }
                }
            }
        }
    }

    public void divineJusticePillar(Location target) {
        Color white = Color.fromRGB(255, 255, 255);
        
        // Pillar from sky
        for (double y = target.getY() + 20; y >= target.getY(); y -= 0.5) {
            Location pillarPoint = target.clone();
            pillarPoint.setY(y);
            
            spawnColoredParticle(pillarPoint, white, 10, 1.5);
            pillarPoint.getWorld().spawnParticle(Particle.END_ROD, pillarPoint, 5);
            pillarPoint.getWorld().spawnParticle(Particle.GLOW, pillarPoint, 3);
            
            // Expanding ring at each level
            for (int ring = 0; ring < 2; ring++) {
                double ringRadius = 1 + ring * 0.5;
                for (int angle = 0; angle < 360; angle += 20) {
                    double rad = Math.toRadians(angle);
                    double rx = pillarPoint.getX() + ringRadius * Math.cos(rad);
                    double rz = pillarPoint.getZ() + ringRadius * Math.sin(rad);
                    Location ringPoint = new Location(pillarPoint.getWorld(), rx, pillarPoint.getY(), rz);
                    spawnColoredParticle(ringPoint, white, 1, 0.8);
                }
            }
        }
        
        // Ground explosion
        for (int i = 0; i < 100; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double r = Math.random() * 3;
            double x = target.getX() + r * Math.cos(theta);
            double z = target.getZ() + r * Math.sin(theta);
            Location particleLoc = new Location(target.getWorld(), x, target.getY(), z);
            spawnColoredParticle(particleLoc, white, 2, 1.0);
            particleLoc.getWorld().spawnParticle(Particle.END_ROD, particleLoc, 2);
        }
    }

    // DASH MACE VFX (Purple)
    public void dashMaceDash(Location start, Location end) {
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double distance = start.distance(end);
        
        for (double i = 0; i <= distance; i += 0.3) {
            Location point = start.clone().add(direction.clone().multiply(i));
            
            Color purple = Color.fromRGB(128, 0, 128);
            spawnColoredParticle(point, purple, 8, 1.5);
            point.getWorld().spawnParticle(Particle.PORTAL, point, 3);
            
            // Spiral trail
            double spiralRadius = 0.8;
            double spiralAngle = i * 0.8;
            double sx = point.getX() + spiralRadius * Math.cos(spiralAngle);
            double sy = point.getY() + spiralRadius * Math.sin(spiralAngle);
            double sz = point.getZ() + spiralRadius * Math.sin(spiralAngle);
            Location spiralPoint = new Location(point.getWorld(), sx, sy, sz);
            spawnColoredParticle(spiralPoint, purple, 3, 1.0);
        }
    }

    // EDGE OF ASTRAL PLANE VFX (Purple, Red, White)
    public void edgeOfAstralPlaneSlash(Location start, Location end) {
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double distance = start.distance(end);
        
        for (double i = 0; i <= distance; i += 0.2) {
            Location point = start.clone().add(direction.clone().multiply(i));
            
            Color purple = Color.fromRGB(128, 0, 128);
            Color red = Color.fromRGB(255, 0, 0);
            Color white = Color.fromRGB(255, 255, 255);
            
            // Main slash line
            spawnColoredParticle(point, purple, 5, 1.2);
            spawnColoredParticle(point, red, 3, 1.0);
            spawnColoredParticle(point, white, 2, 0.8);
            
            // Expanding wave effect
            for (int wave = 0; wave < 2; wave++) {
                double waveOffset = wave * 0.3;
                double waveRadius = 0.5 + wave * 0.3;
                for (int angle = 0; angle < 180; angle += 15) {
                    double rad = Math.toRadians(angle);
                    double wx = point.getX() + waveRadius * Math.cos(rad);
                    double wy = point.getY() + waveOffset;
                    double wz = point.getZ() + waveRadius * Math.sin(rad);
                    Location wavePoint = new Location(point.getWorld(), wx, wy, wz);
                    spawnColoredParticle(wavePoint, purple, 1, 0.6);
                }
            }
        }
    }

    public void edgeOfAstralPlanePull(Location center) {
        Color purple = Color.fromRGB(128, 0, 128);
        Color red = Color.fromRGB(255, 0, 0);
        Color white = Color.fromRGB(255, 255, 255);
        
        // Black hole effect
        for (int i = 0; i < 200; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double r = Math.random() * 10;
            double x = center.getX() + r * Math.cos(theta);
            double z = center.getZ() + r * Math.sin(theta);
            
            Location particleLoc = new Location(center.getWorld(), x, center.getY(), z);
            
            // Spiral inward
            Vector toCenter = center.toVector().subtract(particleLoc.toVector()).normalize();
            for (double j = 0; j < r; j += 0.5) {
                Location spiralPoint = particleLoc.clone().add(toCenter.clone().multiply(j));
                double spiralAngle = j * 0.5;
                double sx = spiralPoint.getX() + 0.5 * Math.cos(spiralAngle);
                double sz = spiralPoint.getZ() + 0.5 * Math.sin(spiralAngle);
                Location finalPoint = new Location(spiralPoint.getWorld(), sx, spiralPoint.getY(), sz);
                
                spawnColoredParticle(finalPoint, purple, 1, 0.8);
                spawnColoredParticle(finalPoint, red, 1, 0.6);
            }
        }
        
        // Central sphere
        for (int i = 0; i < 50; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = Math.random() * 2;
            double x = r * Math.sin(phi) * Math.cos(theta);
            double y = r * Math.sin(phi) * Math.sin(theta);
            double z = r * Math.cos(phi);
            Location spherePoint = center.clone().add(x, y, z);
            spawnColoredParticle(spherePoint, white, 2, 1.0);
        }
    }

    // OCEAN'S RAGE VFX (Water, Blue)
    public void oceansRageWhirlpool(Location center) {
        Color waterBlue = Color.fromRGB(0, 191, 255);
        Color deepBlue = Color.fromRGB(0, 0, 139);
        
        // Whirlpool spiral
        for (int layer = 0; layer < 5; layer++) {
            double layerY = center.getY() + layer * 0.5;
            for (double angle = 0; angle < 360; angle += 10) {
                double rad = Math.toRadians(angle);
                double radius = 8 - layer * 1.5;
                double x = center.getX() + radius * Math.cos(rad);
                double z = center.getZ() + radius * Math.sin(rad);
                Location particleLoc = new Location(center.getWorld(), x, layerY, z);
                
                spawnColoredParticle(particleLoc, waterBlue, 3, 1.0);
                spawnColoredParticle(particleLoc, deepBlue, 2, 0.8);
                particleLoc.getWorld().spawnParticle(Particle.DRIPPING_WATER, particleLoc, 2);
                particleLoc.getWorld().spawnParticle(Particle.BUBBLE, particleLoc, 2);
            }
        }
        
        // Water droplets falling
        for (int i = 0; i < 100; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double r = Math.random() * 8;
            double x = center.getX() + r * Math.cos(theta);
            double z = center.getZ() + r * Math.sin(theta);
            Location dropLoc = new Location(center.getWorld(), x, center.getY() + 5, z);
            spawnColoredParticle(dropLoc, waterBlue, 2, 0.8);
            dropLoc.getWorld().spawnParticle(Particle.DRIP_WATER, dropLoc, 3);
        }
    }

    public void oceansRageSlam(Location target) {
        Color waterBlue = Color.fromRGB(0, 191, 255);
        Color deepBlue = Color.fromRGB(0, 0, 139);
        
        // Water explosion
        for (int i = 0; i < 150; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = Math.random() * 6;
            double x = target.getX() + r * Math.sin(phi) * Math.cos(theta);
            double y = target.getY() + r * Math.sin(phi) * Math.sin(theta);
            double z = target.getZ() + r * Math.cos(phi);
            Location particleLoc = target.clone().add(x, y, z);
            
            spawnColoredParticle(particleLoc, waterBlue, 3, 1.2);
            spawnColoredParticle(particleLoc, deepBlue, 2, 1.0);
            particleLoc.getWorld().spawnParticle(Particle.DRIPPING_WATER, particleLoc, 3);
            particleLoc.getWorld().spawnParticle(Particle.BUBBLE, particleLoc, 2);
        }
        
        // Water ring
        for (int ring = 0; ring < 3; ring++) {
            double ringRadius = 2 + ring * 1.5;
            for (int angle = 0; angle < 360; angle += 15) {
                double rad = Math.toRadians(angle);
                double x = target.getX() + ringRadius * Math.cos(rad);
                double z = target.getZ() + ringRadius * Math.sin(rad);
                Location ringPoint = new Location(target.getWorld(), x, target.getY(), z);
                spawnColoredParticle(ringPoint, waterBlue, 2, 1.0);
                ringPoint.getWorld().spawnParticle(Particle.SPLASH, ringPoint, 2);
            }
        }
    }

    // WORLDBREAKER VFX (Crazy colors)
    public void worldbreakerSoar(Location start, Location end) {
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double distance = start.distance(end);
        
        for (double i = 0; i <= distance; i += 0.3) {
            Location point = start.clone().add(direction.clone().multiply(i));
            
            // Random crazy colors
            Color[] colors = {
                Color.fromRGB(255, 0, 0),
                Color.fromRGB(0, 255, 0),
                Color.fromRGB(0, 0, 255),
                Color.fromRGB(255, 255, 0),
                Color.fromRGB(255, 0, 255),
                Color.fromRGB(0, 255, 255)
            };
            
            Color randomColor = colors[(int) (Math.random() * colors.length)];
            spawnColoredParticle(point, randomColor, 8, 1.5);
            point.getWorld().spawnParticle(Particle.EXPLOSION, point, 2);
            
            // Chaos spiral
            double spiralRadius = 1.0;
            double spiralAngle = i * 1.5;
            double sx = point.getX() + spiralRadius * Math.cos(spiralAngle);
            double sy = point.getY() + spiralRadius * Math.sin(spiralAngle);
            double sz = point.getZ() + spiralRadius * Math.sin(spiralAngle);
            Location spiralPoint = new Location(point.getWorld(), sx, sy, sz);
            spawnColoredParticle(spiralPoint, randomColor, 4, 1.0);
        }
    }

    public void worldbreakerImpact(Location center) {
        // Massive explosion
        for (int i = 0; i < 300; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = Math.random() * 10;
            double x = center.getX() + r * Math.sin(phi) * Math.cos(theta);
            double y = center.getY() + r * Math.sin(phi) * Math.sin(theta);
            double z = center.getZ() + r * Math.cos(phi);
            Location particleLoc = center.clone().add(x, y, z);
            
            Color[] colors = {
                Color.fromRGB(255, 0, 0),
                Color.fromRGB(255, 165, 0),
                Color.fromRGB(255, 255, 0),
                Color.fromRGB(255, 255, 255)
            };
            Color randomColor = colors[(int) (Math.random() * colors.length)];
            
            spawnColoredParticle(particleLoc, randomColor, 3, 1.5);
            particleLoc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 3);
            particleLoc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 2);
        }
        
        // Shockwave ring
        for (int ring = 0; ring < 5; ring++) {
            double ringRadius = 2 + ring * 2;
            for (int angle = 0; angle < 360; angle += 10) {
                double rad = Math.toRadians(angle);
                double x = center.getX() + ringRadius * Math.cos(rad);
                double z = center.getZ() + ringRadius * Math.sin(rad);
                Location ringPoint = new Location(center.getWorld(), x, center.getY(), z);
                ringPoint.getWorld().spawnParticle(Particle.SQUID_INK, ringPoint, 1);
            }
        }
    }

    // ABOMINABLE GREAT SABER VFX (ONLY Purple)
    public void abominableGreatSaberDash(Location start, Location end) {
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double distance = start.distance(end);
        
        for (double i = 0; i <= distance; i += 0.3) {
            Location point = start.clone().add(direction.clone().multiply(i));
            
            Color purple = Color.fromRGB(128, 0, 128);
            Color darkPurple = Color.fromRGB(75, 0, 130);
            
            spawnColoredParticle(point, purple, 10, 1.8);
            spawnColoredParticle(point, darkPurple, 5, 1.5);
            point.getWorld().spawnParticle(Particle.PORTAL, point, 4);
            
            // Wide purple trail
            for (int width = -1; width <= 1; width++) {
                double wx = point.getX() + width * 0.5;
                double wz = point.getZ() + width * 0.5;
                Location widthPoint = new Location(point.getWorld(), wx, point.getY(), wz);
                spawnColoredParticle(widthPoint, purple, 3, 1.0);
            }
        }
    }

    public void abominableGreatSaberMark(Location target) {
        Color purple = Color.fromRGB(128, 0, 128);
        Color darkPurple = Color.fromRGB(75, 0, 130);
        
        // Purple sphere around target
        for (int i = 0; i < 100; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = 2 + Math.random();
            double x = r * Math.sin(phi) * Math.cos(theta);
            double y = r * Math.sin(phi) * Math.sin(theta);
            double z = r * Math.cos(phi);
            Location particleLoc = target.clone().add(x, y, z);
            spawnColoredParticle(particleLoc, purple, 2, 1.2);
            spawnColoredParticle(particleLoc, darkPurple, 1, 1.0);
        }
    }

    // DIVINE AXE RHITTA VFX (Red, Orange, Yellow - Sun-like)
    public void divineAxeRhittaSun(Location target) {
        Color red = Color.fromRGB(255, 0, 0);
        Color orange = Color.fromRGB(255, 165, 0);
        Color yellow = Color.fromRGB(255, 255, 0);
        
        // Mini sun
        for (int i = 0; i < 200; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = Math.random() * 3;
            double x = target.getX() + r * Math.sin(phi) * Math.cos(theta);
            double y = target.getY() + r * Math.sin(phi) * Math.sin(theta);
            double z = target.getZ() + r * Math.cos(phi);
            Location particleLoc = target.clone().add(x, y, z);
            
            Color[] sunColors = {red, orange, yellow};
            Color sunColor = sunColors[(int) (Math.random() * sunColors.length)];
            
            spawnColoredParticle(particleLoc, sunColor, 3, 1.5);
            particleLoc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 3);
            particleLoc.getWorld().spawnParticle(Particle.LAVA, particleLoc, 1);
        }
        
        // Sun rays
        for (int ray = 0; ray < 12; ray++) {
            double rayAngle = Math.toRadians(ray * 30);
            Vector rayDir = new Vector(Math.cos(rayAngle), 0, Math.sin(rayAngle));
            for (double i = 0; i < 5; i += 0.3) {
                Location rayPoint = target.clone().add(rayDir.clone().multiply(i));
                spawnColoredParticle(rayPoint, yellow, 2, 1.0);
                rayPoint.getWorld().spawnParticle(Particle.FLAME, rayPoint, 2);
            }
        }
    }

    public void divineAxeRhittaJudgment(Location target) {
        Color red = Color.fromRGB(255, 0, 0);
        Color orange = Color.fromRGB(255, 165, 0);
        Color yellow = Color.fromRGB(255, 255, 0);
        
        // Massive sun pillar
        for (double y = target.getY() + 30; y >= target.getY(); y -= 0.3) {
            Location pillarPoint = target.clone();
            pillarPoint.setY(y);
            
            for (int i = 0; i < 10; i++) {
                double theta = Math.random() * 2 * Math.PI;
                double r = Math.random() * 2;
                double x = pillarPoint.getX() + r * Math.cos(theta);
                double z = pillarPoint.getZ() + r * Math.sin(theta);
                Location particleLoc = new Location(pillarPoint.getWorld(), x, pillarPoint.getY(), z);
                
                Color[] sunColors = {red, orange, yellow};
                Color sunColor = sunColors[(int) (Math.random() * sunColors.length)];
                
                spawnColoredParticle(particleLoc, sunColor, 2, 1.2);
                particleLoc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 2);
            }
        }
        
        // Ground explosion
        for (int i = 0; i < 150; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double r = Math.random() * 5;
            double x = target.getX() + r * Math.cos(theta);
            double z = target.getZ() + r * Math.sin(theta);
            Location particleLoc = new Location(target.getWorld(), x, target.getY(), z);
            spawnColoredParticle(particleLoc, red, 3, 1.5);
            particleLoc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 2);
            particleLoc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 3);
        }
    }

    // MYSTICAL SPELLBLADE VFX (Pink, Purple, White)
    public void mysticalSpellbladeAbsorb(Location target) {
        Color pink = Color.fromRGB(255, 105, 180);
        Color purple = Color.fromRGB(128, 0, 128);
        Color white = Color.fromRGB(255, 255, 255);
        
        // Shield effect
        for (int i = 0; i < 100; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = 1.5 + Math.random() * 0.5;
            double x = r * Math.sin(phi) * Math.cos(theta);
            double y = r * Math.sin(phi) * Math.sin(theta);
            double z = r * Math.cos(phi);
            Location particleLoc = target.clone().add(x, y, z);
            
            Color[] magicColors = {pink, purple, white};
            Color magicColor = magicColors[(int) (Math.random() * magicColors.length)];
            
            spawnColoredParticle(particleLoc, magicColor, 2, 1.0);
            particleLoc.getWorld().spawnParticle(Particle.ENCHANT, particleLoc, 1);
        }
    }

    public void mysticalSpellbladeEmpower(Location target) {
        Color pink = Color.fromRGB(255, 105, 180);
        Color purple = Color.fromRGB(128, 0, 128);
        Color white = Color.fromRGB(255, 255, 255);
        
        // Aura effect
        for (int i = 0; i < 200; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double r = Math.random() * 2;
            double x = target.getX() + r * Math.cos(theta);
            double z = target.getZ() + r * Math.sin(theta);
            double y = target.getY() + Math.random() * 3;
            Location particleLoc = new Location(target.getWorld(), x, y, z);
            
            Color[] magicColors = {pink, purple, white};
            Color magicColor = magicColors[(int) (Math.random() * magicColors.length)];
            
            spawnColoredParticle(particleLoc, magicColor, 2, 1.0);
            particleLoc.getWorld().spawnParticle(Particle.ENCHANT, particleLoc, 1);
        }
    }

    public void mysticalSpellbladeBolt(Location start, Location end) {
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double distance = start.distance(end);
        
        for (double i = 0; i <= distance; i += 0.2) {
            Location point = start.clone().add(direction.clone().multiply(i));
            
            Color pink = Color.fromRGB(255, 105, 180);
            Color purple = Color.fromRGB(128, 0, 128);
            Color white = Color.fromRGB(255, 255, 255);
            
            spawnColoredParticle(point, pink, 3, 1.0);
            spawnColoredParticle(point, purple, 2, 0.8);
            spawnColoredParticle(point, white, 1, 0.6);
            point.getWorld().spawnParticle(Particle.ENCHANT, point, 1);
        }
    }

    public void mysticalSpellbladeExplosion(Location target) {
        Color pink = Color.fromRGB(255, 105, 180);
        Color purple = Color.fromRGB(128, 0, 128);
        Color white = Color.fromRGB(255, 255, 255);
        
        for (int i = 0; i < 150; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = Math.random() * 4;
            double x = target.getX() + r * Math.sin(phi) * Math.cos(theta);
            double y = target.getY() + r * Math.sin(phi) * Math.sin(theta);
            double z = target.getZ() + r * Math.cos(phi);
            Location particleLoc = target.clone().add(x, y, z);
            
            Color[] magicColors = {pink, purple, white};
            Color magicColor = magicColors[(int) (Math.random() * magicColors.length)];
            
            spawnColoredParticle(particleLoc, magicColor, 3, 1.2);
            particleLoc.getWorld().spawnParticle(Particle.ENCHANT, particleLoc, 2);
            particleLoc.getWorld().spawnParticle(Particle.SPELL_WITCH, particleLoc, 2);
        }
    }

    // DEMON LORD'S GREAT AXE VFX (Purple)
    public void demonLordsRoar(Location center) {
        Color purple = Color.fromRGB(128, 0, 128);
        Color darkPurple = Color.fromRGB(75, 0, 130);
        
        // Expanding purple sphere
        for (int i = 0; i < 200; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = Math.random() * 8;
            double x = center.getX() + r * Math.sin(phi) * Math.cos(theta);
            double y = center.getY() + r * Math.sin(phi) * Math.sin(theta);
            double z = center.getZ() + r * Math.cos(phi);
            Location particleLoc = center.clone().add(x, y, z);
            
            spawnColoredParticle(particleLoc, purple, 3, 1.2);
            spawnColoredParticle(particleLoc, darkPurple, 2, 1.0);
            particleLoc.getWorld().spawnParticle(Particle.SQUID_INK, particleLoc, 2);
        }
        
        // Shockwave
        for (int ring = 0; ring < 3; ring++) {
            double ringRadius = 2 + ring * 2;
            for (int angle = 0; angle < 360; angle += 15) {
                double rad = Math.toRadians(angle);
                double x = center.getX() + ringRadius * Math.cos(rad);
                double z = center.getZ() + ringRadius * Math.sin(rad);
                Location ringPoint = new Location(center.getWorld(), x, center.getY(), z);
                spawnColoredParticle(ringPoint, purple, 2, 1.0);
                ringPoint.getWorld().spawnParticle(Particle.SQUID_INK, ringPoint, 1);
            }
        }
    }

    public void demonLordsCrater(Location center) {
        Color purple = Color.fromRGB(128, 0, 128);
        Color darkPurple = Color.fromRGB(75, 0, 130);
        
        // Crater formation
        for (int i = 0; i < 150; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double r = Math.random() * 5;
            double x = center.getX() + r * Math.cos(theta);
            double z = center.getZ() + r * Math.sin(theta);
            Location particleLoc = new Location(center.getWorld(), x, center.getY(), z);
            
            spawnColoredParticle(particleLoc, purple, 4, 1.5);
            spawnColoredParticle(particleLoc, darkPurple, 3, 1.2);
            particleLoc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 2);
        }
        
        // Energy burst
        for (int i = 0; i < 100; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = Math.random() * 6;
            double x = center.getX() + r * Math.sin(phi) * Math.cos(theta);
            double y = center.getY() + r * Math.sin(phi) * Math.sin(theta);
            double z = center.getZ() + r * Math.cos(phi);
            Location particleLoc = center.clone().add(x, y, z);
            spawnColoredParticle(particleLoc, darkPurple, 2, 1.0);
            particleLoc.getWorld().spawnParticle(Particle.PORTAL, particleLoc, 2);
        }
    }

    // CREATION SPLITTER VFX (Red dominant, Black)
    public void creationSplitterTeleport(Location start, Location end) {
        Color red = Color.fromRGB(255, 0, 0);
        Color darkRed = Color.fromRGB(139, 0, 0);
        Color black = Color.fromRGB(0, 0, 0);
        
        // Red-black rift
        for (double i = 0; i <= 1; i += 0.1) {
            Location point = start.clone().add(end.toVector().subtract(start.toVector()).multiply(i));
            
            spawnColoredParticle(point, red, 8, 1.5);
            spawnColoredParticle(point, darkRed, 5, 1.2);
            spawnColoredParticle(point, black, 3, 1.0);
            point.getWorld().spawnParticle(Particle.SQUID_INK, point, 3);
        }
    }

    public void creationSplitterRift(Location start, Location end) {
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double distance = start.distance(end);
        
        for (double i = 0; i <= distance; i += 0.2) {
            Location point = start.clone().add(direction.clone().multiply(i));
            
            Color red = Color.fromRGB(255, 0, 0);
            Color darkRed = Color.fromRGB(139, 0, 0);
            Color black = Color.fromRGB(0, 0, 0);
            
            spawnColoredParticle(point, red, 10, 1.8);
            spawnColoredParticle(point, darkRed, 7, 1.5);
            spawnColoredParticle(point, black, 5, 1.2);
            point.getWorld().spawnParticle(Particle.SQUID_INK, point, 4);
            
            // Rift edges
            for (int edge = -1; edge <= 1; edge += 2) {
                double ex = point.getX() + edge * 0.5;
                double ez = point.getZ() + edge * 0.5;
                Location edgePoint = new Location(point.getWorld(), ex, point.getY(), ez);
                spawnColoredParticle(edgePoint, black, 3, 1.0);
            }
        }
    }

    public void creationSplitterDetonate(Location target) {
        Color red = Color.fromRGB(255, 0, 0);
        Color darkRed = Color.fromRGB(139, 0, 0);
        Color black = Color.fromRGB(0, 0, 0);
        
        for (int i = 0; i < 200; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double phi = Math.random() * Math.PI;
            double r = Math.random() * 5;
            double x = target.getX() + r * Math.sin(phi) * Math.cos(theta);
            double y = target.getY() + r * Math.sin(phi) * Math.sin(theta);
            double z = target.getZ() + r * Math.cos(phi);
            Location particleLoc = target.clone().add(x, y, z);
            
            spawnColoredParticle(particleLoc, red, 4, 1.5);
            spawnColoredParticle(particleLoc, darkRed, 3, 1.2);
            spawnColoredParticle(particleLoc, black, 2, 1.0);
            particleLoc.getWorld().spawnParticle(Particle.EXPLOSION, particleLoc, 2);
        }
    }

    // SUNBREAK VFX (Sun-like - Red, Orange, Yellow)
    public void sunbreakBeam(Location start, Location end) {
        Vector direction = end.toVector().subtract(start.toVector()).normalize();
        double distance = start.distance(end);
        
        for (double i = 0; i <= distance; i += 0.2) {
            Location point = start.clone().add(direction.clone().multiply(i));
            
            Color red = Color.fromRGB(255, 0, 0);
            Color orange = Color.fromRGB(255, 165, 0);
            Color yellow = Color.fromRGB(255, 255, 0);
            
            spawnColoredParticle(point, red, 4, 1.2);
            spawnColoredParticle(point, orange, 3, 1.0);
            spawnColoredParticle(point, yellow, 2, 0.8);
            point.getWorld().spawnParticle(Particle.FLAME, point, 2);
        }
    }

    public void sunbreakPillars(Location center) {
        Color red = Color.fromRGB(255, 0, 0);
        Color orange = Color.fromRGB(255, 165, 0);
        Color yellow = Color.fromRGB(255, 255, 0);
        
        // Multiple sun pillars around
        for (int pillar = 0; pillar < 8; pillar++) {
            double pillarAngle = Math.toRadians(pillar * 45);
            double px = center.getX() + 3 * Math.cos(pillarAngle);
            double pz = center.getZ() + 3 * Math.sin(pillarAngle);
            Location pillarBase = new Location(center.getWorld(), px, center.getY(), pz);
            
            for (double y = pillarBase.getY(); y <= pillarBase.getY() + 8; y += 0.3) {
                Location pillarPoint = pillarBase.clone();
                pillarPoint.setY(y);
                
                Color[] sunColors = {red, orange, yellow};
                Color sunColor = sunColors[(int) (Math.random() * sunColors.length)];
                
                spawnColoredParticle(pillarPoint, sunColor, 3, 1.0);
                pillarPoint.getWorld().spawnParticle(Particle.FLAME, pillarPoint, 2);
            }
        }
        
        // Central explosion
        for (int i = 0; i < 100; i++) {
            double theta = Math.random() * 2 * Math.PI;
            double r = Math.random() * 4;
            double x = center.getX() + r * Math.cos(theta);
            double z = center.getZ() + r * Math.sin(theta);
            Location particleLoc = new Location(center.getWorld(), x, center.getY(), z);
            spawnColoredParticle(particleLoc, yellow, 3, 1.2);
            particleLoc.getWorld().spawnParticle(Particle.FLAME, particleLoc, 2);
        }
    }
}
