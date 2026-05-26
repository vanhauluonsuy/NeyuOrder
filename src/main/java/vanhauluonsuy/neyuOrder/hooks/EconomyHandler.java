package vanhauluonsuy.neyuOrder.hooks;

import org.bukkit.OfflinePlayer;
import vanhauluonsuy.neyuOrder.core.CurrencyType;

public interface EconomyHandler {
    boolean has(OfflinePlayer player, double amount, CurrencyType currency);
    void withdraw(OfflinePlayer player, double amount, CurrencyType currency);
    void deposit(OfflinePlayer player, double amount, CurrencyType currency);
    String format(double amount, CurrencyType currency);
}
