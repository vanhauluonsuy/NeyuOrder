package vanhauluonsuy.neyuOrder.gui.impl;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vanhauluonsuy.neyuOrder.NeyuOrder;
import vanhauluonsuy.neyuOrder.core.Order;
import vanhauluonsuy.neyuOrder.core.OrderStatus;
import vanhauluonsuy.neyuOrder.gui.Menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderManageMenu extends Menu {
    private final NeyuOrder plugin;
    private final Order order;

    public OrderManageMenu(NeyuOrder plugin, Order order) {
        super(27, ChatColor.translateAlternateColorCodes('&', plugin.getGuiConfig().getString("gui.order-manage.title", "&6Manage Order")));
        this.plugin = plugin;
        this.order = order;
    }

    @Override
    public void setMenuItems() {
        inventory.clear();
        
        addInfoItem();
        addStaticItem("gui.order-manage.cancel-item", 12);
        addStaticItem("gui.order-manage.collect-item", 14);
    }

    private void addInfoItem() {
        int slot = plugin.getGuiConfig().getInt("gui.order-manage.order-info-item.slot", 13);
        String displayName = plugin.getGuiConfig().getString("gui.order-manage.order-info-item.display-name", "&6Order Info");
        List<String> lore = plugin.getGuiConfig().getStringList("gui.order-manage.order-info-item.lore");
        
        ItemStack item = order.getItem().clone();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', displayName.replace("%material%", order.getItem().getType().name())));
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', line
                    .replace("%required%", String.valueOf(order.getAmount()))
                    .replace("%price%", String.valueOf(order.getPrice()))
                    .replace("%received%", String.valueOf(order.getReceived()))
                    .replace("%paid%", String.valueOf(order.getPaid()))
                    .replace("%total%", String.valueOf(order.getAmount() * order.getPrice()))
                ));
            }
            meta.setLore(coloredLore);
            item.setItemMeta(meta);
        }
        inventory.setItem(slot, item);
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

        if (slot == 12) {
            // Cancel Order
            order.setStatus(OrderStatus.CANCELLED);
            plugin.getDatabase().updateOrder(order);
            player.sendMessage(plugin.getMessage("order-cancelled"));
            player.closeInventory();
        } else if (slot == 14) {
            // Collect Items
            if (order.getReceived() > 0) {
                ItemStack items = order.getItem().clone();
                items.setAmount(order.getReceived());
                
                Map<Integer, ItemStack> overflow = player.getInventory().addItem(items);
                if (!overflow.isEmpty()) {
                    for (ItemStack item : overflow.values()) {
                        player.getWorld().dropItemNaturally(player.getLocation(), item);
                    }
                    player.sendMessage(ChatColor.YELLOW + "Some items didn't fit in your inventory and were dropped on the ground!");
                }
                
                order.setReceived(0);
                plugin.getDatabase().updateOrder(order);
                player.sendMessage(plugin.getMessage("order-collected"));
                setMenuItems();
            }
        }
    }
}
