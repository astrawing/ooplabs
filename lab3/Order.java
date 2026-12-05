import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Order {
    private static int counter = 0;

    private final int id;
    private final User user;
    private final Map<Product, Integer> requested;
    private Map<Product, Integer> accepted = new LinkedHashMap<>();
    private OrderStatus status = OrderStatus.CREATED;
    private Warehouse warehouse;
    private Picker picker;
    private Courier courier;
    private long createdAt;
    private long expectedDeliveryAt = -1;
    private long assembledAt = -1;
    private long deliveredAt = -1;
    private final List<String> log = new ArrayList<>();

    Order(User user, Map<Product, Integer> requested) {
        this.id = ++counter;
        this.user = user;
        this.requested = requested;
    }

    public int getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Map<Product, Integer> getRequested() {
        return Collections.unmodifiableMap(requested);
    }

    public Map<Product, Integer> getAccepted() {
        return Collections.unmodifiableMap(accepted);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public Picker getPicker() {
        return picker;
    }

    public Courier getCourier() {
        return courier;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getExpectedDeliveryAt() {
        return expectedDeliveryAt;
    }

    public long getAssembledAt() {
        return assembledAt;
    }

    public long getDeliveredAt() {
        return deliveredAt;
    }

    public List<String> getLog() {
        return Collections.unmodifiableList(log);
    }

    void setCreatedAt(long t) {
        createdAt = t;
    }

    void setExpectedDeliveryAt(long t) {
        expectedDeliveryAt = t;
    }

    void assignWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    void setStatus(OrderStatus s) {
        status = s;
    }

    void log(long time, String message) {
        log.add("[" + TimeUtil.format(time) + "] " + message);
    }

    void complete(Warehouse w, DeliveryEstimate e) {
        warehouse = w;
        accepted = new LinkedHashMap<>(e.getAccepted());
        picker = e.getPicker();
        courier = e.getCourier();
        assembledAt = e.getReadyAt();
        deliveredAt = e.getDeliveredAt();
        status = OrderStatus.DELIVERED;
    }

    @Override
    public String toString() {
        return "Заказ #" + id + " [" + status + "]";
    }
}
