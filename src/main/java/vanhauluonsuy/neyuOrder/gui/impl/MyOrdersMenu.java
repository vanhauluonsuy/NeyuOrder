package vanhauluonsuy.neyuOrder.gui.impl;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vanhauluonsuy.neyuOrder.NeyuOrder;
import vanhauluonsuy.neyuOrder.core.Order;
import vanhauluonsuy.neyuOrder.gui.Menu;
import vanhauluonsuy.neyuOrder.gui.impl.OrderManageMenu;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MyOrdersMenu extends Menu {
    private final NeyuOrder plugin;

    public MyOrdersMenu(NeyuOrder plugin, Player player) {
        super(36, ChatColor.translateAlternateColorCodes('&', plugin.getGuiConfig().getString("gui.my-order.title", "&6Your Orders")));
        this.plugin = plugin;
    }

    @Override
    public void setMenuItems() {
        inventory.clear();
        // The inherited 'player' field is now used
        
        List<Order> myOrders = plugin.getOrderManager().getActiveOrders().stream()
                .filter(o -> o.getOwner().equals(player.getUniqueId()))
                .collect(Collectors.toList());

        for (int i = 0; i < myOrders.size() && i < 27; i++) {
            Order order = myOrders.get(i);
            inventory.setItem(i, createOrderItem(order));
        }

        addStaticItem("gui.my-order.create-item", 31);
        // Border items
        for (int i = 27; i < 36; i++) {
            if (i != 31) addStaticItem("gui.my-order.border-item", i);
        }
    }

    private ItemStack createOrderItem(Order order) {
        ItemStack item = order.getItem().clone();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String name = plugin.getGuiConfig().getString("gui.my-order.order-item.display-name", "&6%player%'s Order");
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name.replace("%player%", "You")));
            
            List<String> lore = plugin.getGuiConfig().getStringList("gui.my-order.order-item.lore");
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', line
                    .replace("%amount%", String.valueOf(order.getAmount()))
                    .replace("%material%", order.getItem().getType().name())
                    .replace("%price%", String.valueOf(order.getPrice()))
                    .replace("%received%", String.valueOf(order.getReceived()))
                    .replace("%required%", String.valueOf(order.getAmount()))
                    .replace("%paid%", String.valueOf(order.getPaid()))
                    .replace("%total%", String.valueOf(order.getAmount() * order.getPrice()))
                ));
            }
            meta.setLore(coloredLore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private void addStaticItem(String path, int slot) {
        String materialName = plugin.getGuiConfig().getString(path + ".material", "STONE");
        String displayName = plugin.getGuiConfig().getString(path + ".display-name", "");
        List<String> lore = plugin.getGuiConfig().getStringList(path + ".lore");
        
        ItemStack item = new ItemStack(Material.valueOf(materialName));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', displayName));
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) coloredLore.add(ChatColor.translateAlternateColorCodes('&', line));
            meta.setLore(coloredLore);
            item.setItemMeta(meta);
        }
        inventory.setItem(slot, item);
    }

    @Override
    public void handleMenu(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        int slot = event.getSlot();

        if (slot == 31) {
            new CreateOrderMenu(plugin, player).open(player);
        } else if (slot < 27 && event.getCurrentItem() != null) {
            List<Order> myOrders = plugin.getOrderManager().getActiveOrders().stream()
                    .filter(o -> o.getOwner().equals(player.getUniqueId()))
                    .collect(Collectors.toList());
            if (slot < myOrders.size()) {
                new OrderManageMenu(plugin, myOrders.get(slot)).open(player);
            }
        }
    }
}
