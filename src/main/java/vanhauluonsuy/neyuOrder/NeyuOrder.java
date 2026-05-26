package vanhauluonsuy.neyuOrder;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;
import vanhauluonsuy.neyuOrder.commands.OrderCommand;
import vanhauluonsuy.neyuOrder.core.Order;
import vanhauluonsuy.neyuOrder.core.OrderManager;
import vanhauluonsuy.neyuOrder.core.OrderStatus;
import vanhauluonsuy.neyuOrder.database.DatabaseManager;
import vanhauluonsuy.neyuOrder.database.impl.SQLiteDatabase;
import vanhauluonsuy.neyuOrder.gui.MenuManager;
import vanhauluonsuy.neyuOrder.hooks.EconomyHandler;
import vanhauluonsuy.neyuOrder.hooks.impl.UniversalEconomyHandler;

import java.io.File;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public final class NeyuOrder extends JavaPlugin {
    private static NeyuOrder instance;
    private DatabaseManager database;
    private OrderManager orderManager;
    private EconomyHandler economyHandler;
    private vanhauluonsuy.neyuOrder.hooks.impl.MMOItemsHook mmoItemsHook;

    @Override
    public void onEnable() {
        instance = this;
        loadConfigs();
        
        // Initialize Hooks
        economyHandler = new UniversalEconomyHandler();
        mmoItemsHook = new vanhauluonsuy.neyuOrder.hooks.impl.MMOItemsHook();
        if (getConfig().getBoolean("integrations.mmoitems.enabled", false)) {
            mmoItemsHook.loadOrderableItems(getConfig().getStringList("integrations.mmoitems.orderable-files"));
        }

        // Register Commands and Listeners
        getCommand("order").setExecutor(new OrderCommand(this));
        getServer().getPluginManager().registerEvents(new MenuManager(), this);
        
        database = new SQLiteDatabase(new File(getDataFolder(), "orders.db"), getLogger());

        database.connect().thenRun(() -> {
            // Initialize Managers
            orderManager = new OrderManager(this, database);
            orderManager.loadOrders();
            
            // Expiration Task
            Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
                long now = System.currentTimeMillis();
                for (Order order : orderManager.getActiveOrders()) {
                    if (order.getStatus() == OrderStatus.ACTIVE && order.getExpireAt() < now) {
                        order.setStatus(OrderStatus.EXPIRED);
                        database.updateOrder(order);
                    }
                }
            }, 20 * 60, 20 * 60); // Check every minute
            
            getLogger().info("NeyuOrder has been enabled!");
        });
    }

    @Override
    public void onDisable() {
        if (database != null) {
            database.disconnect();
        }
    }

    private FileConfiguration messagesConfig;
    private FileConfiguration guiConfig;

    private void loadConfigs() {
        saveDefaultConfig();
        saveResource("messages.yml", false);
        saveResource("gui.yml", false);
        saveResource("mmoitems-orders.yml", false);
        messagesConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "messages.yml"));
        guiConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "gui.yml"));
        
        // Load MMOItems orders if enabled
        if (getConfig().getBoolean("hooks.mmoitems.enabled", false)) {
            String path = getConfig().getString("hooks.mmoitems.orderable-file", "mmoitems-orders.yml");
            File file = new File(getDataFolder(), path);
            if (!file.exists()) saveResource(path, false);
            // We will pass this to MMOItemsHook later
        }
    }

    public String getMessage(String path) {
        String msg = messagesConfig.getString("messages." + path);
        if (msg == null) return "Message missing: " + path;
        return ChatColor.translateAlternateColorCodes('&', messagesConfig.getString("messages.prefix", "") + msg);
    }

    public FileConfiguration getGuiConfig() {
        return guiConfig;
    }

    public static NeyuOrder getInstance() {
        return instance;
    }

    public DatabaseManager getDatabase() {
        return database;
    }

    public OrderManager getOrderManager() {
        return orderManager;
    }

    public EconomyHandler getEconomyHandler() {
        return economyHandler;
    }

    public vanhauluonsuy.neyuOrder.hooks.impl.MMOItemsHook getMMOItemsHook() {
        return mmoItemsHook;
    }
}
