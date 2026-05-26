package vanhauluonsuy.neyuOrder.hooks.impl;

import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPoints;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;
import vanhauluonsuy.neyuOrder.core.CurrencyType;
import vanhauluonsuy.neyuOrder.hooks.EconomyHandler;

public class UniversalEconomyHandler implements EconomyHandler {
    private Economy vaultEconomy;
    private PlayerPointsAPI pointsAPI;

    public UniversalEconomyHandler() {
        setupVault();
        setupPlayerPoints();
    }

    private void setupVault() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) return;
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (rsp != null) vaultEconomy = rsp.getProvider();
    }

    private void setupPlayerPoints() {
        if (Bukkit.getPluginManager().getPlugin("PlayerPoints") == null) return;
        pointsAPI = PlayerPoints.getInstance().getAPI();
    }

    @Override
    public boolean has(OfflinePlayer player, double amount, CurrencyType currency) {
        if (currency == CurrencyType.MONEY) {
            return vaultEconomy != null && vaultEconomy.has(player, amount);
        } else {
            return pointsAPI != null && pointsAPI.look(player.getUniqueId()) >= (int) amount;
        }
    }

    @Override
    public void withdraw(OfflinePlayer player, double amount, CurrencyType currency) {
        if (currency == CurrencyType.MONEY) {
            if (vaultEconomy != null) vaultEconomy.withdrawPlayer(player, amount);
        } else {
            if (pointsAPI != null) pointsAPI.take(player.getUniqueId(), (int) amount);
        }
    }

    @Override
    public void deposit(OfflinePlayer player, double amount, CurrencyType currency) {
        if (currency == CurrencyType.MONEY) {
            if (vaultEconomy != null) vaultEconomy.depositPlayer(player, amount);
        } else {
            if (pointsAPI != null) pointsAPI.give(player.getUniqueId(), (int) amount);
        }
    }

    @Override
    public String format(double amount, CurrencyType currency) {
        if (currency == CurrencyType.MONEY) {
            return vaultEconomy != null ? vaultEconomy.format(amount) : "$" + amount;
        } else {
            return (int) amount + " Points";
        }
    }
}
