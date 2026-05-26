package vanhauluonsuy.neyuOrder.gui.impl;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import vanhauluonsuy.neyuOrder.NeyuOrder;
import vanhauluonsuy.neyuOrder.gui.Menu;

import java.util.List;

public class MMOItemSelectMenu extends Menu {
    private final NeyuOrder plugin;
    private int page = 0;

    public MMOItemSelectMenu(NeyuOrder plugin, Player player) {
        super(54, ChatColor.translateAlternateColorCodes('&', "&6Select MMOItem"));
        this.plugin = plugin;
        this.player = player;
    }

    @Override
    public void setMenuItems() {
        inventory.clear();
        List<String> ids = plugin.getMMOItemsHook().getOrderableIds();
        
        int start = page * 45;
        int end = Math.min(start + 45, ids.size());
        
        for (int i = start; i < end; i++) {
            String id = ids.get(i);
            ItemStack item = plugin.getMMOItemsHook().getItem(id);
            if (item != null) {
                inventory.addItem(item);
            }
        }
        
        // Navigation items
        // ... (Similar to OrderListMenu)
    }

    @Override
    public void handleMenu(InventoryClickEvent event) {
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null) return;
        
        // Logic to pass selected item back to CreateOrderMenu
        // We can use a callback or update the session
        // For now, let's assume CreateOrderMenu has a static session map
        CreateOrderMenu.updateSessionItem(player.getUniqueId(), clicked);
        new CreateOrderMenu(plugin, player).open(player);
    }
}
