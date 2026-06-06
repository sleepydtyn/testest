# AstralMajestica

A powerful Minecraft Paper 1.21.1 plugin featuring 12 unique weapons with advanced abilities, VFX, and a keybind system.

## Features

- **12 Unique Weapons**: Each with distinct abilities, passives, and visual effects
- **Advanced VFX**: Math-based particle effects with unique color schemes for each weapon
- **Keybind System**: Customizable keybinds for abilities (Left Click, Crouch+Left Click, Crouch+Right Click)
- **HUD System**: Real-time cooldown display with gradient colors
- **Marking System**: Glowing effect on marked enemies with weapon-specific colors
- **Sound Effects**: Custom sounds for all abilities
- **Aesthetic GUIs**: Beautiful weapon and ability configuration interfaces

## Weapons

1. **True Excalibur** (Netherite Sword) - Light blue/blue/dark blue VFX
   - Gate of Babylon, Golden Beam, Ultimate Beam
   - Passive: Excalibur's Will (Infinite Strength II)

2. **Divine Justice** (Trident) - White VFX
   - Teleport Dash, Sunbeam
   - Passive: Solar Mark

3. **Dash Mace** (Mace) - Purple VFX
   - Sky Dash
   - Passive: Weakening Mark

4. **Edge of the Astral Plane** (Netherite Sword) - Purple/red/white VFX
   - Dimensional Slash, Void Pull
   - Passives: Potent Restock, Mark of Void

5. **Ocean's Rage** (Trident) - Water/blue VFX
   - Whirlpool, Tidal Slam
   - Passive: Ocean's Blessing

6. **Worldbreaker** (Mace) - Crazy color VFX
   - Sky Soar
   - Passive: Unstoppable Force

7. **Abominable Great Saber** (Netherite Sword) - Purple VFX
   - Corrupted Dash, Soul Mark
   - Passives: Abominable Vitality, Infernal Resistance

8. **Divine Axe Rhitta** (Mace) - Red/orange/yellow sun-like VFX
   - Miniature Sun, Sun God's Judgment
   - Passives: Rising Heat, Solar Power

9. **Mystical Spellblade** (Netherite Sword) - Pink/purple/white VFX
   - Arcane Shield, Mystic Empowerment, Detonation Mark

10. **Demon Lord's Great Axe** (Mace) - Purple VFX
    - Demonic Roar, Crater Strike
    - Passive: Cursed Strikes

11. **Creation Splitter** (Netherite Sword) - Red/black VFX
    - Rift Teleport, Dimensional Rift, Damage Detonation

12. **Sunbreak** (Trident) - Red/orange/yellow VFX
    - Solar Beam, Solar Strike
    - Passive: Escalating Fury

## Commands

- `/astral` - Opens weapon GUI
- `/astral gui` - Opens weapon GUI
- `/astral ability` - Opens ability configuration GUI

## Requirements

- Java 21
- Paper 1.21.1
- Maven (for building)

## Building

### Using Maven
```bash
mvn clean package
```

The compiled JAR will be in `target/AstralMajestica-1.0.0.jar`

### Using IDE
Import as a Maven project and build using your IDE's build tools.

## Installation

1. Build the plugin using Maven
2. Copy the JAR from `target/` to your server's `plugins/` folder
3. Restart the server
4. Configure settings in `plugins/AstralMajestica/config.yml`

## Configuration

Edit `plugins/AstralMajestica/config.yml` to customize:
- Sound effects toggle
- Particle effects toggle
- HUD settings
- Damage/cooldown multipliers

## Keybind System

- **Swords/Maces**: Left Click, Crouch+Left Click, Crouch+Right Click
- **Tridents/Spears**: Crouch+Left Click, Crouch+Right Click only

Use `/astral ability` to configure keybinds for each weapon.

## GitHub Actions

The project includes a GitHub Actions workflow that automatically builds the plugin on push/PR to main or develop branches.

## License

This project is proprietary software.

## Support

For issues or questions, please contact the development team.
