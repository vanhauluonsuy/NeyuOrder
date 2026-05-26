package vanhauluonsuy.neyuOrder.gui.impl;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vanhauluonsuy.neyuOrder.NeyuOrder;
import vanhauluonsuy.neyuOrder.core.Order;
import vanhauluonsuy.neyuOrder.gui.Menu;
import vanhauluonsuy.neyuOrder.gui.impl.CreateOrderMenu;

import java.util.ArrayList;
import java.util.List;

public class OrderListMenu extends Menu {
    private final NeyuOrder plugin;
    private int page = 0;

    public OrderListMenu(NeyuOrder plugin) {
        super(54, ChatColor.translateAlternateColorCodes('&', plugin.getGuiConfig().getString("gui.order.title", "&6Orders").replace("%page%", "1")));
        this.plugin = plugin;
    }

    @Override
    public void setMenuItems() {
        inventory.clear();
        
        List<Order> activeOrders = plugin.getOrderManager().getActiveOrders();
        int start = page * 45;
        int end = Math.min(start + 45, activeOrders.size());
        
        for (int i = start; i < end; i++) {
            Order order = activeOrders.get(i);
            inventory.setItem(i - start, createOrderItem(order));
        }
        
        // Navigation and static items (from gui.yml)
        addStaticItem("gui.order.create-item", 51);
        addStaticItem("gui.order.refresh-item", 49);
        addStaticItem("gui.order.search-item", 50);
        addStaticItem("gui.order.filter-item", 48);
        addStaticItem("gui.order.sort-item", 47);
        addStaticItem("gui.order.previous-page-item", 45);
        addStaticItem("gui.order.next-page-item", 53);
    }

    private ItemStack createOrderItem(Order order) {
        ItemStack item = order.getItem().clone();
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            String name = plugin.getGuiConfig().getString("gui.order.order-item.display-name", "&6%player%'s Order");
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name.replace("%player%", Bukkit.getOfflinePlayer(order.getOwner()).getName() != null ? Bukkit.getOfflinePlayer(order.getOwner()).getName() : "Unknown")));
            
            List<String> lore = plugin.getGuiConfig().getStringList("gui.order.order-item.lore");
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', line
                    .replace("%type%", order.getItem().getType().name())
                    .replace("%price%", String.valueOf(order.getPrice()))
                    .replace("%received%", String.valueOf(order.getReceived()))
                    .replace("%required%", String.valueOf(order.getAmount()))
                    .replace("%paid%", String.valueOf(order.getPaid()))
                    .replace("%total_paid%", String.valueOf(order.getAmount() * order.getPrice()))
                    .replace("%player%", Bukkit.getOfflinePlayer(order.getOwner()).getName() != null ? Bukkit.getOfflinePlayer(order.getOwner()).getName() : "Unknown")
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
        
        if (slot == 51) {
            new CreateOrderMenu(plugin, player).open(player);
        } else if (slot == 49) {
            setMenuItems();
        } else if (slot == 45) {
            if (page > 0) {
                page--;
                setMenuItems();
            }
        } else if (slot == 53) {
            List<Order> activeOrders = plugin.getOrderManager().getActiveOrders();
            if ((page + 1) * 45 < activeOrders.size()) {
                page++;
                setMenuItems();
            }
        } else if (slot < 45 && event.getCurrentItem() != null) {
            // Fulfill logic
            List<Order> activeOrders = plugin.getOrderManager().getActiveOrders();
            int index = slot + (page * 45);
            if (index < activeOrders.size()) {
                Order order = activeOrders.get(index);
                if (order.getOwner().equals(player.getUniqueId())) {
                    player.sendMessage(ChatColor.RED + "You cannot fulfill your own order!");
                    return;
                }
                
                // For simplicity, fulfill 1 item or stack? 
                // Let's try to fulfill as many as player has up to required amount.
                if (plugin.getOrderManager().fulfillOrder(player, order, 1)) {
                    player.sendMessage(plugin.getMessage("order-fulfilled")
                        .replace("%player%", Bukkit.getOfflinePlayer(order.getOwner()).getName())
                        .replace("%reward%", plugin.getEconomyHandler().format(order.getPrice(), order.getCurrency())));
                    setMenuItems();
                } else {
                    player.sendMessage(ChatColor.RED + "You do not have the required item!");
                }
            }
        }
    }
}
