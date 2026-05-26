package vanhauluonsuy.neyuOrder.gui.impl;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vanhauluonsuy.neyuOrder.NeyuOrder;
import vanhauluonsuy.neyuOrder.core.CurrencyType;
import vanhauluonsuy.neyuOrder.core.Order;
import vanhauluonsuy.neyuOrder.core.OrderStatus;
import vanhauluonsuy.neyuOrder.gui.Menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CreateOrderMenu extends Menu {
    private final NeyuOrder plugin;
    private static final Map<UUID, OrderSession> sessions = new HashMap<>();

    public CreateOrderMenu(NeyuOrder plugin, Player player) {
        super(27, ChatColor.translateAlternateColorCodes('&', plugin.getGuiConfig().getString("gui.create-order.title", "&6Create Order")));
        this.plugin = plugin;
        sessions.putIfAbsent(player.getUniqueId(), new OrderSession());
    }

    @Override
    public void setMenuItems() {
        inventory.clear();
        OrderSession session = sessions.get(player.getUniqueId());
        
        // Slot 10: Select Item (Displays current item)
        ItemStack currentItem = session.item.clone();
        ItemMeta meta = currentItem.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
            lore.add("");
            lore.add(ChatColor.YELLOW + "Click to change item");
            meta.setLore(lore);
            currentItem.setItemMeta(meta);
        }
        inventory.setItem(10, currentItem);

        // Slots for Amount: 12 (-1), 13 (Current), 14 (+1)
        addControlItem(12, Material.RED_STAINED_GLASS_PANE, "&c-1 Amount");
        addSessionItem("gui.create-order.amount-item", 13, String.valueOf(session.amount));
        addControlItem(14, Material.GREEN_STAINED_GLASS_PANE, "&a+1 Amount");

        // Slots for Price: 21 (-10), 22 (Current), 23 (+10)
        addControlItem(21, Material.RED_STAINED_GLASS_PANE, "&c-10 Price");
        addSessionItem("gui.create-order.price-item", 22, String.valueOf(session.price));
        addControlItem(23, Material.GREEN_STAINED_GLASS_PANE, "&a+10 Price");

        // Slot 40: Toggle Currency
        addControlItem(40, session.currency == CurrencyType.MONEY ? Material.GOLD_INGOT : Material.SUNFLOWER, 
            "&eCurrency: &f" + session.currency.name());

        // Slot 44: Confirm
        addSessionItem("gui.create-order.confirm-item", 44, session.item.getType().name(), String.valueOf(session.amount), String.valueOf(session.price), String.valueOf(session.amount * session.price));
    }

    private void addControlItem(int slot, Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
            item.setItemMeta(meta);
        }
        inventory.setItem(slot, item);
    }

    public static void updateSessionItem(UUID uuid, ItemStack item) {
        if (sessions.containsKey(uuid)) {
            sessions.get(uuid).item = item.clone();
        }
    }

    @Override
    public void handleMenu(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        OrderSession session = sessions.get(player.getUniqueId());
        int slot = event.getSlot();

        if (slot == 10) {
            new MMOItemSelectMenu(plugin, player).open(player);
        } else if (slot == 12) {
            session.amount = Math.max(1, session.amount - 1);
            setMenuItems();
        } else if (slot == 14) {
            session.amount += 1;
            setMenuItems();
        } else if (slot == 21) {
            session.price = Math.max(1, session.price - 10);
            setMenuItems();
        } else if (slot == 23) {
            session.price += 10;
            setMenuItems();
        } else if (slot == 40) {
            session.currency = (session.currency == CurrencyType.MONEY) ? CurrencyType.POINTS : CurrencyType.MONEY;
            setMenuItems();
        } else if (slot == 44) {
            // Confirm logic (same as before but using session.item)
            double totalCost = session.amount * session.price;
            if (!plugin.getEconomyHandler().has(player, totalCost, session.currency)) {
                player.sendMessage(plugin.getMessage("insufficient-funds"));
                return;
            }

            plugin.getEconomyHandler().withdraw(player, totalCost, session.currency);
            
            Order order = new Order(
                0,
                player.getUniqueId(),
                session.item,
                session.amount,
                session.price,
                session.currency,
                System.currentTimeMillis(),
                System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000),
                OrderStatus.ACTIVE
            );

            plugin.getOrderManager().createOrder(order);
            player.sendMessage(plugin.getMessage("order-created")
                .replace("%amount%", String.valueOf(session.amount))
                .replace("%item%", session.item.getType().name())
                .replace("%price%", String.valueOf(session.price)));
            
            player.closeInventory();
            sessions.remove(player.getUniqueId());
        }
    }

    private void addSessionItem(String path, int slot, String... placeholders) {
        String materialName = plugin.getGuiConfig().getString(path + ".material", "STONE");
        String displayName = plugin.getGuiConfig().getString(path + ".display-name", "");
        List<String> lore = plugin.getGuiConfig().getStringList(path + ".lore");
        
        ItemStack item = new ItemStack(Material.valueOf(materialName));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', displayName));
            List<String> coloredLore = new ArrayList<>();
            for (String line : lore) {
                String processedLine = line;
                if (placeholders.length > 0 && processedLine.contains("%material%")) processedLine = processedLine.replace("%material%", placeholders[0]);
                if (placeholders.length > 1 && processedLine.contains("%amount%")) processedLine = processedLine.replace("%amount%", placeholders[1]);
                if (placeholders.length > 2 && processedLine.contains("%price%")) processedLine = processedLine.replace("%price%", placeholders[2]);
                if (placeholders.length > 3 && processedLine.contains("%total%")) processedLine = processedLine.replace("%total%", placeholders[3]);
                coloredLore.add(ChatColor.translateAlternateColorCodes('&', processedLine));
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
    public void onClose(org.bukkit.event.inventory.InventoryCloseEvent event) {
        sessions.remove(event.getPlayer().getUniqueId());
    }

    private static class OrderSession {
        ItemStack item = new ItemStack(Material.STONE);
        int amount = 1;
        double price = 10.0;
        CurrencyType currency = CurrencyType.MONEY;
    }
}
