package vanhauluonsuy.neyuOrder.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import vanhauluonsuy.neyuOrder.NeyuOrder;
import vanhauluonsuy.neyuOrder.gui.impl.CreateOrderMenu;
import vanhauluonsuy.neyuOrder.gui.impl.MyOrdersMenu;
import vanhauluonsuy.neyuOrder.gui.impl.OrderListMenu;

public class OrderCommand implements CommandExecutor {
    private final NeyuOrder plugin;

    public OrderCommand(NeyuOrder plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (args.length == 0) {
            new OrderListMenu(plugin).open(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("create")) {
            new CreateOrderMenu(plugin, player).open(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("my")) {
            new MyOrdersMenu(plugin, player).open(player);
            return true;
        }

        return false;
    }
}
