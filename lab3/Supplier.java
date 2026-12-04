import java.util.HashMap;
import java.util.Map;

public class Supplier {
    private final int id;
    private final String name;
    private final Map<Product, Integer> available = new HashMap<>();

    public Supplier(int id, String name, Map<Product, Integer> initialStock) {
        this.id = id;
        this.name = name;
        initialStock.forEach((p, q) -> {
            if (q < 0) {
                throw new IllegalArgumentException("Отрицательное количество");
            }
            available.put(p, q);
        });
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAvailable(Product product) {
        return available.getOrDefault(product, 0);
    }

    public int supply(Product product, int quantity) {
        if (quantity <= 0) {
            return 0;
        }
        int delivered = Math.min(quantity, getAvailable(product));
        if (delivered > 0) {
            available.merge(product, -delivered, Integer::sum);
        }
        return delivered;
    }
}
