package vanhauluonsuy.neyuOrder.core;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import vanhauluonsuy.neyuOrder.NeyuOrder;
import vanhauluonsuy.neyuOrder.database.DatabaseManager;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class OrderManager {
    private final NeyuOrder plugin;
    private final DatabaseManager database;
    private final Map<Integer, Order> orders = new ConcurrentHashMap<>();

    public OrderManager(NeyuOrder plugin, DatabaseManager database) {
        this.plugin = plugin;
        this.database = database;
    }

    public void loadOrders() {
        database.loadOrders().thenAccept(loadedOrders -> {
            orders.clear();
            for (Order order : loadedOrders) {
                orders.put(order.getId(), order);
            }
            plugin.getLogger().info("Loaded " + orders.size() + " orders from database.");
        });
    }

    public void createOrder(Order order) {
        database.saveOrder(order).thenAccept(id -> {
            if (id != -1) {
                order.setId(id);
                orders.put(id, order);
                plugin.getLogger().info("Created new order with ID: " + id);
            }
        });
    }

    public boolean fulfillOrder(Player seller, Order order, int amount) {
        if (order.getStatus() != OrderStatus.ACTIVE) return false;
        
        ItemStack required = order.getItem().clone();
        required.setAmount(1); // We check per item or stack? Let's say amount is total items.
        
        if (!seller.getInventory().containsAtLeast(required, amount)) {
            return false;
        }

        // Remove items from seller
        ItemStack toRemove = required.clone();
        toRemove.setAmount(amount);
        Map<Integer, ItemStack> remaining = seller.getInventory().removeItem(toRemove);
        
        if (!remaining.isEmpty()) {
            // Failed to remove all items (shouldn't happen because of containsAtLeast, but safety first)
            // If some were removed, we might need to give them back? 
            // Better: If it fails, give back the ones that WERE removed.
            int removedCount = amount;
            for (ItemStack left : remaining.values()) {
                removedCount -= left.getAmount();
            }
            if (removedCount > 0) {
                ItemStack giveBack = required.clone();
                giveBack.setAmount(removedCount);
                seller.getInventory().addItem(giveBack);
            }
            return false;
        }

        // Update order status
        int newReceived = order.getReceived() + amount;
        order.setReceived(newReceived);
        
        double payment = amount * order.getPrice();
        order.setPaid(order.getPaid() + payment);

        if (newReceived >= order.getAmount()) {
            order.setStatus(OrderStatus.COMPLETED);
        }

        // Pay seller
        plugin.getEconomyHandler().deposit(seller, payment, order.getCurrency());
        
        // Update DB
        database.updateOrder(order);
        return true;
    }

    public List<Order> getActiveOrders() {
        return orders.values().stream()
                .filter(o -> o.getStatus() == OrderStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public Order getOrder(int id) {
        return orders.get(id);
    }
}
