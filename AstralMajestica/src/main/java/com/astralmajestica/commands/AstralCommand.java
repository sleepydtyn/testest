package com.astralmajestica.commands;

import com.astralmajestica.AstralMajestica;
import com.astralmajestica.gui.AbilityGUI;
import com.astralmajestica.gui.WeaponGUI;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AstralCommand implements CommandExecutor {

    private final AstralMajestica plugin;
    private final WeaponGUI weaponGUI;
    private final AbilityGUI abilityGUI;

    public AstralCommand(AstralMajestica plugin) {
        this.plugin = plugin;
        this.weaponGUI = new WeaponGUI(plugin);
        this.abilityGUI = new AbilityGUI(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            weaponGUI.openWeaponGUI(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "gui":
                weaponGUI.openWeaponGUI(player);
                break;
            case "ability":
                abilityGUI.openAbilityGUI(player);
                break;
            default:
                weaponGUI.openWeaponGUI(player);
                break;
        }

        return true;
    }
}
