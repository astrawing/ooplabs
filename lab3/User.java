import java.util.LinkedHashMap;
import java.util.Map;

public class User {
    private final int id;
    private final String name;
    private final Location address;
    private final int toleratedMissingPositions;

    public User(int id, String name, Location address) {
        this(id, name, address, 0);
    }

    public User(int id, String name, Location address, int toleratedMissingPositions) {
        if (toleratedMissingPositions < 0) {
            throw new IllegalArgumentException("Допустимое количество пропусков не может быть отрицательным");
        }
        this.id = id;
        this.name = name;
        this.address = address;
        this.toleratedMissingPositions = toleratedMissingPositions;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getAddress() {
        return address;
    }

    public int getToleratedMissingPositions() {
        return toleratedMissingPositions;
    }

    public Order createOrder(Map<Product, Integer> items) {
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Пустой заказ");
        }
        items.values().forEach(q -> {
            if (q <= 0) {
                throw new IllegalArgumentException("Количество должно быть положительным");
            }
        });
        return new Order(this, new LinkedHashMap<>(items));
    }

    @Override
    public String toString() {
        return "Пользователь " + name + " " + address;
    }
}
