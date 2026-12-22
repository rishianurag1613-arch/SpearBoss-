package dev.spearbosses;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AdminCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("spearboss.admin")) return true;
        if (args.length < 2) {
            sender.sendMessage("Usage: /spearboss <give|summon> <tier> [player]");
            return true;
        }
        SpearTier tier;
        try {
            tier = SpearTier.valueOf(args[1].toUpperCase());
        } catch (IllegalArgumentException ex) {
            sender.sendMessage("Unknown tier. Use wood, stone, copper, iron, gold, diamond or netherite.");
            return true;
        }
        Player target = args.length >= 3 ? Bukkit.getPlayer(args[2]) :
                (sender instanceof Player p ? p : null);
        if (target == null) {
            sender.sendMessage("Player not found.");
            return true;
        }
        if (args[0].equalsIgnoreCase("give")) {
            target.getInventory().addItem(SpearItems.createSpear(tier));
        } else if (args[0].equalsIgnoreCase("summon")) {
            target.getInventory().addItem(SpearItems.createSummonItem(tier));
        }
        return true;
    }
}
