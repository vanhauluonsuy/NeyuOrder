package vanhauluonsuy.neyuOrder.database;

import vanhauluonsuy.neyuOrder.core.Order;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface DatabaseManager {
    CompletableFuture<Void> connect();
    void disconnect();
    
    CompletableFuture<Integer> saveOrder(Order order);
    CompletableFuture<Void> updateOrder(Order order);
    CompletableFuture<List<Order>> loadOrders();
    CompletableFuture<Void> deleteOrder(int orderId);
}
