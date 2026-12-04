import java.util.Collections;
import java.util.Map;

public final class DeliveryEstimate {
    private final Warehouse warehouse;
    private final Map<Product, Integer> accepted;
    private final Map<Product, Integer> missing;
    private final Picker picker;
    private final Courier courier;
    private final long pickStart;
    private final long readyAt;
    private final long deliveredAt;
    private final long courierBackAt;

    DeliveryEstimate(Warehouse warehouse, Map<Product, Integer> accepted, Map<Product, Integer> missing,
                     Picker picker, Courier courier, long pickStart, long readyAt,
                     long deliveredAt, long courierBackAt) {
        this.warehouse = warehouse;
        this.accepted = accepted;
        this.missing = missing;
        this.picker = picker;
        this.courier = courier;
        this.pickStart = pickStart;
        this.readyAt = readyAt;
        this.deliveredAt = deliveredAt;
        this.courierBackAt = courierBackAt;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public Map<Product, Integer> getAccepted() {
        return Collections.unmodifiableMap(accepted);
    }

    public Map<Product, Integer> getMissing() {
        return Collections.unmodifiableMap(missing);
    }

    public boolean isComplete() {
        return missing.isEmpty();
    }

    public Picker getPicker() {
        return picker;
    }

    public Courier getCourier() {
        return courier;
    }

    public long getPickStart() {
        return pickStart;
    }

    public long getReadyAt() {
        return readyAt;
    }

    public long getDeliveredAt() {
        return deliveredAt;
    }

    public long getCourierBackAt() {
        return courierBackAt;
    }
}
