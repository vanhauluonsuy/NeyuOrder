package vanhauluonsuy.neyuOrder.util;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class SchedulerUtil {
    public static void runAsync(Plugin plugin, Runnable task) {
        // Standard Paper/Spigot Async Scheduler
        Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
    }

    public static void runSync(Plugin plugin, Runnable task) {
        // Standard Paper/Spigot Sync Scheduler
        Bukkit.getScheduler().runTask(plugin, task);
    }
}
