package com.astralmajestica.vfx;

import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;

/**
 * Data-driven VFX effect definition.
 * Contains all parameters for a visual effect including timing, positioning, scale, orientation, and intensity.
 * Each weapon can have unique VFX definitions for different attacks and events.
 */
public class VFXEffectDefinition {
    
    private final String id;
    private final String effectType;
    private final Particle particleType;
    private final Color color;
    
    // Timing parameters
    private final int duration;
    private final int delay;
    private final int interval;
    
    // Positioning parameters
    private final AttachmentPoint attachmentPoint;
    private final Vector offset;
    private final double heightOffset;
    
    // Scale parameters
    private final double scale;
    private final double radius;
    private final double length;
    
    // Orientation parameters
    private final Vector direction;
    private final double rotationSpeed;
    
    // Intensity parameters
    private final int particleCount;
    private final double particleSize;
    private final double density;
    
    // Trigger conditions
    private final TriggerCondition triggerCondition;
    private final boolean loop;
    
    /**
     * Attachment point enum for where VFX should spawn
     */
    public enum AttachmentPoint {
        WEAPON,
        HAND,
        BODY,
        HEAD,
        FEET,
        GROUND,
        TARGET,
        PROJECTILE,
        CUSTOM
    }
    
    /**
     * Trigger condition enum for when VFX should spawn
     */
    public enum TriggerCondition {
        ON_ATTACK,
        ON_HIT,
        ON_COOLDOWN_START,
        ON_COOLDOWN_END,
        ON_PASSIVE,
        ON_IDLE,
        ON_DEATH,
        ON_SPAWN,
        CUSTOM
    }
    
    /**
     * Builder class for VFXEffectDefinition
     */
    public static class Builder {
        private String id;
        private String effectType;
        private Particle particleType = Particle.DUST;
        private Color color = Color.WHITE;
        private int duration = 20;
        private int delay = 0;
        private int interval = 1;
        private AttachmentPoint attachmentPoint = AttachmentPoint.WEAPON;
        private Vector offset = new Vector(0, 0, 0);
        private double heightOffset = 0.0;
        private double scale = 1.0;
        private double radius = 1.0;
        private double length = 1.0;
        private Vector direction = new Vector(0, 1, 0);
        private double rotationSpeed = 0.0;
        private int particleCount = 10;
        private double particleSize = 1.0;
        private double density = 1.0;
        private TriggerCondition triggerCondition = TriggerCondition.ON_ATTACK;
        private boolean loop = false;
        
        public Builder(String id, String effectType) {
            this.id = id;
            this.effectType = effectType;
        }
        
        public Builder particleType(Particle particleType) {
            this.particleType = particleType;
            return this;
        }
        
        public Builder color(Color color) {
            this.color = color;
            return this;
        }
        
        public Builder duration(int duration) {
            this.duration = duration;
            return this;
        }
        
        public Builder delay(int delay) {
            this.delay = delay;
            return this;
        }
        
        public Builder interval(int interval) {
            this.interval = interval;
            return this;
        }
        
        public Builder attachmentPoint(AttachmentPoint attachmentPoint) {
            this.attachmentPoint = attachmentPoint;
            return this;
        }
        
        public Builder offset(Vector offset) {
            this.offset = offset;
            return this;
        }
        
        public Builder offset(double x, double y, double z) {
            this.offset = new Vector(x, y, z);
            return this;
        }
        
        public Builder heightOffset(double heightOffset) {
            this.heightOffset = heightOffset;
            return this;
        }
        
        public Builder scale(double scale) {
            this.scale = scale;
            return this;
        }
        
        public Builder radius(double radius) {
            this.radius = radius;
            return this;
        }
        
        public Builder length(double length) {
            this.length = length;
            return this;
        }
        
        public Builder direction(Vector direction) {
            this.direction = direction;
            return this;
        }
        
        public Builder direction(double x, double y, double z) {
            this.direction = new Vector(x, y, z);
            return this;
        }
        
        public Builder rotationSpeed(double rotationSpeed) {
            this.rotationSpeed = rotationSpeed;
            return this;
        }
        
        public Builder particleCount(int particleCount) {
            this.particleCount = particleCount;
            return this;
        }
        
        public Builder particleSize(double particleSize) {
            this.particleSize = particleSize;
            return this;
        }
        
        public Builder density(double density) {
            this.density = density;
            return this;
        }
        
        public Builder triggerCondition(TriggerCondition triggerCondition) {
            this.triggerCondition = triggerCondition;
            return this;
        }
        
        public Builder loop(boolean loop) {
            this.loop = loop;
            return this;
        }
        
        public VFXEffectDefinition build() {
            return new VFXEffectDefinition(this);
        }
    }
    
    private VFXEffectDefinition(Builder builder) {
        this.id = builder.id;
        this.effectType = builder.effectType;
        this.particleType = builder.particleType;
        this.color = builder.color;
        this.duration = builder.duration;
        this.delay = builder.delay;
        this.interval = builder.interval;
        this.attachmentPoint = builder.attachmentPoint;
        this.offset = builder.offset;
        this.heightOffset = builder.heightOffset;
        this.scale = builder.scale;
        this.radius = builder.radius;
        this.length = builder.length;
        this.direction = builder.direction;
        this.rotationSpeed = builder.rotationSpeed;
        this.particleCount = builder.particleCount;
        this.particleSize = builder.particleSize;
        this.density = builder.density;
        this.triggerCondition = builder.triggerCondition;
        this.loop = builder.loop;
    }
    
    // Getters
    public String getId() {
        return id;
    }
    
    public String getEffectType() {
        return effectType;
    }
    
    public Particle getParticleType() {
        return particleType;
    }
    
    public Color getColor() {
        return color;
    }
    
    public int getDuration() {
        return duration;
    }
    
    public int getDelay() {
        return delay;
    }
    
    public int getInterval() {
        return interval;
    }
    
    public AttachmentPoint getAttachmentPoint() {
        return attachmentPoint;
    }
    
    public Vector getOffset() {
        return offset;
    }
    
    public double getHeightOffset() {
        return heightOffset;
    }
    
    public double getScale() {
        return scale;
    }
    
    public double getRadius() {
        return radius;
    }
    
    public double getLength() {
        return length;
    }
    
    public Vector getDirection() {
        return direction;
    }
    
    public double getRotationSpeed() {
        return rotationSpeed;
    }
    
    public int getParticleCount() {
        return particleCount;
    }
    
    public double getParticleSize() {
        return particleSize;
    }
    
    public double getDensity() {
        return density;
    }
    
    public TriggerCondition getTriggerCondition() {
        return triggerCondition;
    }
    
    public boolean isLoop() {
        return loop;
    }
    
    /**
     * Convert to map for serialization
     * @return Map representation
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("effect_type", effectType);
        map.put("particle_type", particleType.name());
        map.put("color", color.asRGB());
        map.put("duration", duration);
        map.put("delay", delay);
        map.put("interval", interval);
        map.put("attachment_point", attachmentPoint.name());
        map.put("offset_x", offset.getX());
        map.put("offset_y", offset.getY());
        map.put("offset_z", offset.getZ());
        map.put("height_offset", heightOffset);
        map.put("scale", scale);
        map.put("radius", radius);
        map.put("length", length);
        map.put("direction_x", direction.getX());
        map.put("direction_y", direction.getY());
        map.put("direction_z", direction.getZ());
        map.put("rotation_speed", rotationSpeed);
        map.put("particle_count", particleCount);
        map.put("particle_size", particleSize);
        map.put("density", density);
        map.put("trigger_condition", triggerCondition.name());
        map.put("loop", loop);
        return map;
    }
    
    /**
     * Create from map for deserialization
     * @param map The map to create from
     * @return VFXEffectDefinition instance
     */
    public static VFXEffectDefinition fromMap(Map<String, Object> map) {
        Builder builder = new Builder(
            (String) map.get("id"),
            (String) map.get("effect_type")
        );
        
        if (map.containsKey("particle_type")) {
            builder.particleType(Particle.valueOf((String) map.get("particle_type")));
        }
        
        if (map.containsKey("color")) {
            int rgb = (int) map.get("color");
            builder.color(Color.fromRGB(rgb));
        }
        
        if (map.containsKey("duration")) {
            builder.duration((int) map.get("duration"));
        }
        
        if (map.containsKey("delay")) {
            builder.delay((int) map.get("delay"));
        }
        
        if (map.containsKey("interval")) {
            builder.interval((int) map.get("interval"));
        }
        
        if (map.containsKey("attachment_point")) {
            builder.attachmentPoint(AttachmentPoint.valueOf((String) map.get("attachment_point")));
        }
        
        if (map.containsKey("offset_x") && map.containsKey("offset_y") && map.containsKey("offset_z")) {
            builder.offset(
                (double) map.get("offset_x"),
                (double) map.get("offset_y"),
                (double) map.get("offset_z")
            );
        }
        
        if (map.containsKey("height_offset")) {
            builder.heightOffset((double) map.get("height_offset"));
        }
        
        if (map.containsKey("scale")) {
            builder.scale((double) map.get("scale"));
        }
        
        if (map.containsKey("radius")) {
            builder.radius((double) map.get("radius"));
        }
        
        if (map.containsKey("length")) {
            builder.length((double) map.get("length"));
        }
        
        if (map.containsKey("direction_x") && map.containsKey("direction_y") && map.containsKey("direction_z")) {
            builder.direction(
                (double) map.get("direction_x"),
                (double) map.get("direction_y"),
                (double) map.get("direction_z")
            );
        }
        
        if (map.containsKey("rotation_speed")) {
            builder.rotationSpeed((double) map.get("rotation_speed"));
        }
        
        if (map.containsKey("particle_count")) {
            builder.particleCount((int) map.get("particle_count"));
        }
        
        if (map.containsKey("particle_size")) {
            builder.particleSize((double) map.get("particle_size"));
        }
        
        if (map.containsKey("density")) {
            builder.density((double) map.get("density"));
        }
        
        if (map.containsKey("trigger_condition")) {
            builder.triggerCondition(TriggerCondition.valueOf((String) map.get("trigger_condition")));
        }
        
        if (map.containsKey("loop")) {
            builder.loop((boolean) map.get("loop"));
        }
        
        return builder.build();
    }
}
