package vanhauluonsuy.neyuOrder.core;

import org.bukkit.inventory.ItemStack;
import java.util.UUID;

public class Order {
    private int id;
    private final UUID owner;
    private final ItemStack item;
    private int amount;
    private final double price;
    private final CurrencyType currency;
    private final long createdAt;
    private long expireAt;
    private OrderStatus status;
    private int received;
    private double paid;

    public Order(int id, UUID owner, ItemStack item, int amount, double price, CurrencyType currency, long createdAt, long expireAt, OrderStatus status) {
        this.id = id;
        this.owner = owner;
        this.item = item;
        this.amount = amount;
        this.price = price;
        this.currency = currency;
        this.createdAt = createdAt;
        this.expireAt = expireAt;
        this.status = status;
        this.received = 0;
        this.paid = 0;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public UUID getOwner() { return owner; }
    public ItemStack getItem() { return item; }
    public int getAmount() { return amount; }
    public double getPrice() { return price; }
    public CurrencyType getCurrency() { return currency; }
    public long getCreatedAt() { return createdAt; }
    public long getExpireAt() { return expireAt; }
    public OrderStatus getStatus() { return status; }
    public int getReceived() { return received; }
    public double getPaid() { return paid; }

    public void setStatus(OrderStatus status) { this.status = status; }
    public void setReceived(int received) { this.received = received; }
    public void setPaid(double paid) { this.paid = paid; }
    public void setAmount(int amount) { this.amount = amount; }
}
