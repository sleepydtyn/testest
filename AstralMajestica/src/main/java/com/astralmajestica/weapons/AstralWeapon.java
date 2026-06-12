package com.astralmajestica.weapons;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.managers.CooldownManager;
import com.astralmajestica.managers.MarkManager;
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

import java.util.ArrayList;
import java.util.List;

public abstract class AstralWeapon {

    protected final AstralMajestica plugin;
    protected final String name;
    protected final Material material;
    protected final String symbol;
    protected final TextColor primaryColor;
    protected final TextColor secondaryColor;
    protected final Color markColor;
    protected final ItemStack itemStack;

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
    }

    protected ItemStack createItemStack() {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(name));
        meta.lore(createLore());
        item.setItemMeta(meta);
        return item;
    }

    protected List<Component> createLore() {
        List<Component> lore = new ArrayList<>();
        lore.add(Component.empty());
        lore.add(getAbilityLore());
        lore.add(getPassiveLore());
        return lore;
    }

    protected abstract Component getAbilityLore();
    protected abstract Component getPassiveLore();

    public String getName() {
        return name;
    }

    public ItemStack getItemStack() {
        return itemStack.clone();
    }

    public String getSymbol() {
        return symbol;
    }

    public TextColor getPrimaryColor() {
        return primaryColor;
    }

    public TextColor getSecondaryColor() {
        return secondaryColor;
    }

    public Color getMarkColor() {
        return markColor;
    }

    public abstract int getAbilityCount();
    public abstract String getAbilityName(int index);
    public abstract void useAbility(Player player, int abilityIndex);
    public void applyPassive(Player player) {
        // Default implementation - can be overridden by specific weapons
    }
    public void applyPassive(Player player, boolean holdingWeapon) {
        // Default implementation - can be overridden by specific weapons
        applyPassive(player);
    }

    protected void playSound(Player player, Sound sound, float volume, float pitch) {
        player.playSound(player.getLocation(), sound, volume, pitch);
    }

    protected void dealDamage(Entity target, double damage) {
        if (target instanceof org.bukkit.entity.LivingEntity) {
            ((org.bukkit.entity.LivingEntity) target).damage(damage * 0.7);
        }
    }

    protected void markPlayer(Player target) {
        MarkManager markManager = plugin.getMarkManager();
        markManager.markPlayer(target, markColor, 10000, name);
    }

    protected boolean isOnCooldown(Player player, String ability) {
        return plugin.getCooldownManager().isOnCooldown(player, ability);
    }

    protected void setCooldown(Player player, String ability, long cooldownMillis) {
        plugin.getCooldownManager().setCooldown(player, ability, cooldownMillis);
    }

    public void spawnIdleAura(Player player) {
        // Default implementation - can be overridden by specific weapons
        Location loc = player.getLocation().add(0, 1, 0);
        
        // Use VFXShapes for infinity sign aura unique per weapon
        try {
            com.astralmajestica.vfx.VFXShapes vfxShapes = new com.astralmajestica.vfx.VFXShapes(plugin);
            vfxShapes.createInfinityAura(player, markColor, 20);
        } catch (Exception e) {
            // Fallback to simple dust particles if VFXShapes fails
            loc.getWorld().spawnParticle(Particle.DUST, loc, 5, new Particle.DustOptions(markColor, 1.0f));
        }
    }

    protected void showPassiveIndication(Player player) {
        // Default implementation - can be overridden by specific weapons
        Location loc = player.getLocation().add(0, 1, 0);
        loc.getWorld().spawnParticle(Particle.ENCHANT, loc, 10);
        playSound(player, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.5f, 1.5f);
    }

    public VFX getVFX() {
        return plugin.getVFX();
    }
}
