package vanhauluonsuy.neyuOrder.gui;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public abstract class Menu implements InventoryHolder {
    protected Inventory inventory;
    protected Player player;

    public Menu(int size, String title) {
        this.inventory = Bukkit.createInventory(this, size, title);
    }

    public abstract void setMenuItems();

    public void open(Player player) {
        this.player = player;
        setMenuItems();
        player.openInventory(inventory);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public abstract void handleMenu(InventoryClickEvent event);

    public void onClose(org.bukkit.event.inventory.InventoryCloseEvent event) {}
}
