import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        Random random = new Random(42);
        Product milk = new Product(1, "Молоко");
        Product bread = new Product(2, "Хлеб");
        Product eggs = new Product(3, "Яйца");

        Supplier supplier = new Supplier(1, "АгроПоставка", Map.of(milk, 50, bread, 20, eggs, 5));
        Warehouse central = new Warehouse(1, "Центральный", new Location(1, 1), random);
        Warehouse north = new Warehouse(2, "Северный", new Location(50, 50), 8, 22, random);

        DeliverySystem system = new DeliverySystem();
        system.addWarehouse(central);
        system.addWarehouse(north);

        for (Warehouse w : new Warehouse[]{central, north}) {
            w.orderFromSupplier(supplier, milk, 20);
            w.orderFromSupplier(supplier, bread, 10);
        }
        north.orderFromSupplier(supplier, eggs, 10);

        long t = TimeUtil.at(0, 9, 0);
        Picker anna = new Picker(1, "Анна");
        Courier boris = new Courier(2, "Борис");
        Picker vera = new Picker(3, "Вера");
        Courier gleb = new Courier(4, "Глеб");
        central.assignShift(anna, 8, t);
        central.assignShift(boris, 8, t);
        north.assignShift(vera, 8, t);
        north.assignShift(gleb, 8, t);

        User ivan = new User(1, "Иван", new Location(4, 5));
        User olga = new User(2, "Ольга", new Location(48, 48), 10);
        User petr = new User(3, "Пётр", new Location(3, 3));
        system.registerUser(ivan);
        system.registerUser(olga);
        system.registerUser(petr);

        Map<Product, Integer> items1 = new LinkedHashMap<>();
        items1.put(milk, 2);
        items1.put(bread, 1);
        Order o1 = system.placeOrder(ivan.createOrder(items1), t);

        Map<Product, Integer> items2 = new LinkedHashMap<>();
        items2.put(eggs, 10);
        items2.put(milk, 1);
        Order o2 = system.placeOrder(olga.createOrder(items2), t);

        Map<Product, Integer> items3 = new LinkedHashMap<>();
        items3.put(milk, 25);
        Order o3 = system.placeOrder(petr.createOrder(items3), t);

        for (Order o : new Order[]{o1, o2, o3}) {
            System.out.println("\n" + o + " → " + o.getWarehouse());
            o.getLog().forEach(System.out::println);
        }

        long pay = anna.finishShift(t + 8 * TimeUtil.HOUR);
        System.out.println("\nАнна получила за смену: " + pay + " р.");
    }
}
