package vanhauluonsuy.neyuOrder.hooks.impl;

import net.Indyuce.mmoitems.MMOItems;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import vanhauluonsuy.neyuOrder.NeyuOrder;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MMOItemsHook {
    private final Map<String, MMOItemData> orderableItems = new HashMap<>();

    public void loadOrderableItems(List<String> filePaths) {
        orderableItems.clear();
        if (filePaths == null) return;
        for (String path : filePaths) {
            File file = new File(path);
            if (!file.exists()) {
                NeyuOrder.getInstance().getLogger().warning("MMOItems file not found: " + path);
                continue;
            }

            YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
            for (String id : config.getKeys(false)) {
                String type = config.getString(id + ".base.type", "UNKNOWN");
                orderableItems.put(id, new MMOItemData(type, id));
            }
        }
    }

    public ItemStack getItem(String id) {
        if (!orderableItems.containsKey(id)) return null;
        MMOItemData data = orderableItems.get(id);
        try {
            return MMOItems.plugin.getItem(data.type, data.id);
        } catch (Exception e) {
            return null;
        }
    }

    public List<String> getOrderableIds() {
        return new ArrayList<>(orderableItems.keySet());
    }

    public boolean isMMOItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return false;
        try {
            return MMOItems.getType(item) != null;
        } catch (NoClassDefFoundError | Exception e) {
            return false;
        }
    }

    private static class MMOItemData {
        String type;
        String id;
        MMOItemData(String type, String id) { this.type = type; this.id = id; }
    }
}
