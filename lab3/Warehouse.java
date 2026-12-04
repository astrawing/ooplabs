import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public class Warehouse {
    public static final long NO_SHOW_FINE = 500;

    private final int id;
    private final String name;
    private final Location location;
    private final int openHour;   
    private final int closeHour;  
    private final Map<Product, Integer> stock = new HashMap<>();
    private final List<Worker> staff = new ArrayList<>();
    private final Random random;

    public Warehouse(int id, String name, Location location, int openHour, int closeHour, Random random) {
        if (openHour < 0 || closeHour > 24 || openHour >= closeHour) {
            throw new IllegalArgumentException("Некорректные часы работы");
        }
        this.id = id;
        this.name = name;
        this.location = location;
        this.openHour = openHour;
        this.closeHour = closeHour;
        this.random = random;
    }

    public Warehouse(int id, String name, Location location, Random random) {
        this(id, name, location, 0, 24, random);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public int getStock(Product product) {
        return stock.getOrDefault(product, 0);
    }

    public Map<Product, Integer> getStockSnapshot() {
        return Collections.unmodifiableMap(new HashMap<>(stock));
    }

    public boolean isOpen(long time) {
        long s = TimeUtil.secondOfDay(time);
        return s >= openHour * TimeUtil.HOUR && s < closeHour * TimeUtil.HOUR;
    }

    public int orderFromSupplier(Supplier supplier, Product product, int quantity) {
        int delivered = supplier.supply(product, quantity);
        if (delivered > 0) {
            stock.merge(product, delivered, Integer::sum);
        }
        return delivered;
    }

    public ShiftResult assignShift(Worker worker, int hours, long now) {
        if (hours <= 0 || worker.hasActiveShift()) {
            return ShiftResult.REJECTED_BUSY;
        }
        if (!isOpen(now)) {
            return ShiftResult.REJECTED_CLOSED;
        }
        long end = now + hours * TimeUtil.HOUR;
        long closing = (now / TimeUtil.DAY) * TimeUtil.DAY + closeHour * TimeUtil.HOUR;
        if (end > closing) {
            return ShiftResult.REJECTED_TOO_LONG;
        }
        if (!worker.willShowUp(random)) {
            worker.fine(NO_SHOW_FINE);
            return ShiftResult.NO_SHOW;
        }
        worker.beginShift(this, now, end);
        if (!staff.contains(worker)) {
            staff.add(worker);
        }
        return ShiftResult.STARTED;
    }

    public Optional<DeliveryEstimate> estimate(Order order, long now) {
        if (!isOpen(now)) {
            return Optional.empty();
        }
        Map<Product, Integer> accepted = new LinkedHashMap<>();
        Map<Product, Integer> missing = new LinkedHashMap<>();
        order.getRequested().forEach((p, qty) -> {
            int take = Math.min(qty, getStock(p));
            if (take > 0) {
                accepted.put(p, take);
            }
            if (take < qty) {
                missing.put(p, qty - take);
            }
        });
        if (accepted.isEmpty()) {
            return Optional.empty();
        }

        long assembly = Picker.assemblySeconds(accepted.size());
        Location target = order.getUser().getAddress();
        long delivery = Courier.deliverySeconds(location, target);
        long back = Courier.returnSeconds(location, target);

        Picker bestPicker = null;
        long bestPickStart = -1;
        for (Worker w : staff) {
            if (w instanceof Picker p) {
                long start = p.earliestStart(now, assembly);
                if (start >= 0 && (bestPicker == null || start < bestPickStart)) {
                    bestPicker = p;
                    bestPickStart = start;
                }
            }
        }
        if (bestPicker == null) {
            return Optional.empty();
        }
        long readyAt = bestPickStart + assembly;

        Courier bestCourier = null;
        long bestCourierStart = -1;
        for (Worker w : staff) {
            if (w instanceof Courier c) {
                long start = c.earliestStart(readyAt, delivery);
                if (start >= 0 && (bestCourier == null || start < bestCourierStart)) {
                    bestCourier = c;
                    bestCourierStart = start;
                }
            }
        }
        if (bestCourier == null) {
            return Optional.empty();
        }
        long deliveredAt = bestCourierStart + delivery;
        return Optional.of(new DeliveryEstimate(this, accepted, missing, bestPicker, bestCourier,
                bestPickStart, readyAt, deliveredAt, deliveredAt + back));
    }

    void fulfil(Order order, DeliveryEstimate e) {
        e.getAccepted().forEach((p, q) -> stock.merge(p, -q, Integer::sum));
        e.getPicker().occupyUntil(e.getReadyAt());
        e.getCourier().occupyUntil(e.getCourierBackAt());
        order.complete(this, e);
        order.log(e.getPickStart(), name + ": " + e.getPicker() + " начал сборку");
        order.log(e.getReadyAt(), e.getPicker() + " собрал заказ и передал " + e.getCourier());
        order.log(e.getDeliveredAt(), e.getCourier() + " вручил заказ пользователю");
        order.log(e.getCourierBackAt(), e.getCourier() + " вернулся на склад и снова свободен");
    }

    @Override
    public String toString() {
        return "Склад «" + name + "» " + location;
    }
}
