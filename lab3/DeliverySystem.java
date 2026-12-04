import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DeliverySystem {
    private final List<Warehouse> warehouses = new ArrayList<>();
    private final Map<Integer, User> users = new HashMap<>();

    public void addWarehouse(Warehouse warehouse) {
        warehouses.add(warehouse);
    }

    public void registerUser(User user) {
        users.put(user.getId(), user);
    }

    public boolean isRegistered(User user) {
        return users.containsKey(user.getId());
    }

    public static final CustomerDecision ALWAYS_ACCEPT = (missing, expected) -> true;
    public static final CustomerDecision ALWAYS_DECLINE = (missing, expected) -> false;

    public Order placeOrder(Order order, long now, CustomerDecision decision) {
        if (!isRegistered(order.getUser())) {
            throw new IllegalStateException("Пользователь не зарегистрирован");
        }
        order.setCreatedAt(now);
        order.log(now, order.getUser() + " создал заказ");

        Optional<DeliveryEstimate> best = warehouses.stream()
                .map(w -> w.estimate(order, now))
                .flatMap(Optional::stream)
                .min(Comparator.comparingLong(DeliveryEstimate::getDeliveredAt)
                        .thenComparingInt(e -> e.getMissing().size()));

        if (best.isEmpty()) {
            order.setStatus(OrderStatus.REJECTED);
            order.log(now, "Нет открытого склада с товаром и свободными работниками — заказ отклонён");
            return order;
        }
        DeliveryEstimate estimate = best.get();
        order.setExpectedDeliveryAt(estimate.getDeliveredAt());
        order.log(now, estimate.getWarehouse() + " берёт заказ, ожидаемая доставка: "
                + TimeUtil.format(estimate.getDeliveredAt()));

        if (!estimate.isComplete()
                && !decision.acceptPartial(estimate.getMissing(), estimate.getDeliveredAt())) {
            order.setStatus(OrderStatus.CANCELLED);
            order.log(now, "Нет товаров " + estimate.getMissing() + " — клиент отказался от заказа");
            return order;
        }
        estimate.getWarehouse().fulfil(order, estimate);
        return order;
    }

    public Order placeOrder(Order order, long now) {
        return placeOrder(order, now, ALWAYS_ACCEPT);
    }
}
