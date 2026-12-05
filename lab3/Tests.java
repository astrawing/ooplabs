import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class Tests {
    static final Product MILK = new Product(1, "Молоко");
    static final Product BREAD = new Product(2, "Хлеб");
    static final Product EGGS = new Product(3, "Яйца");
    static final long T9 = TimeUtil.at(0, 9, 0);
    static int passed = 0;

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("FAILED: " + message);
        }
        passed++;
    }

    static Map<Product, Integer> items(Object... kv) {
        Map<Product, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put((Product) kv[i], (Integer) kv[i + 1]);
        }
        return m;
    }

    static Supplier supplier() {
        return new Supplier(1, "Агро", items(MILK, 100, BREAD, 100, EGGS, 3));
    }

    static Warehouse staffedWarehouse(int id, Location loc, int couriers) {
        Warehouse w = new Warehouse(id, "W" + id, loc, new Random(1));
        Supplier s = supplier();
        w.orderFromSupplier(s, MILK, 20);
        w.orderFromSupplier(s, BREAD, 20);
        check(w.assignShift(new Picker(10 * id, "P" + id), 8, T9) == ShiftResult.STARTED, "picker shift");
        for (int i = 0; i < couriers; i++) {
            check(w.assignShift(new Courier(100 * id + i, "C" + id + i), 8, T9) == ShiftResult.STARTED, "courier shift");
        }
        return w;
    }

    static void testSupplier() {
        Supplier s = supplier();
        check(s.supply(EGGS, 10) == 3, "поставщик привозит сколько может");
        check(s.getAvailable(EGGS) == 0, "у поставщика ничего не осталось");
        Warehouse w = new Warehouse(1, "W", new Location(1, 1), new Random());
        check(w.orderFromSupplier(supplier(), MILK, 40) == 40, "склад получил заказанное");
        check(w.getStock(MILK) == 40, "сток пополнен");
    }

    static void testShiftAndPay() {
        Warehouse w = new Warehouse(1, "W", new Location(1, 1), new Random());
        Picker p = new Picker(1, "Анна");
        check(w.assignShift(p, 8, T9) == ShiftResult.STARTED, "смена выдана");
        check(w.assignShift(p, 2, T9) == ShiftResult.REJECTED_BUSY, "нельзя две смены сразу");
        boolean thrown = false;
        try {
            p.finishShift(T9 + TimeUtil.HOUR);
        } catch (IllegalStateException e) {
            thrown = true;
        }
        check(thrown, "нельзя получить деньги до конца смены");
        check(p.finishShift(T9 + 8 * TimeUtil.HOUR) == 2400, "8 часов * 300 р = 2400 р");
        check(w.assignShift(p, 4, T9 + 8 * TimeUtil.HOUR) == ShiftResult.STARTED, "после выплаты можно взять новую смену");
    }

    static void testDeliveryTiming() {
        DeliverySystem sys = new DeliverySystem();
        Warehouse w = staffedWarehouse(1, new Location(1, 1), 1);
        sys.addWarehouse(w);
        User u = new User(1, "Иван", new Location(4, 5)); 
        sys.registerUser(u);

        Order o = sys.placeOrder(u.createOrder(items(MILK, 2, BREAD, 1)), T9);
        check(o.getStatus() == OrderStatus.DELIVERED, "заказ доставлен");
        check(o.getAssembledAt() == T9 + 90, "сборка 2 позиций = 90 с");
        check(o.getDeliveredAt() == T9 + 90 + 270, "время доставки");
        check(o.getExpectedDeliveryAt() == o.getDeliveredAt(), "ожидаемое время = фактическому");
        check(w.getStock(MILK) == 18 && w.getStock(BREAD) == 19, "стоки обновлены");
        check(o.getCourier().getBusyUntil() == o.getDeliveredAt() + 150, "курьер возвращается 150 с");
    }

    static void testCourierBusy() {
        DeliverySystem sys = new DeliverySystem();
        sys.addWarehouse(staffedWarehouse(1, new Location(1, 1), 1));
        User u = new User(1, "Иван", new Location(4, 5), 2);
        sys.registerUser(u);
        Order a = sys.placeOrder(u.createOrder(items(MILK, 1, BREAD, 1)), T9);
        Order b = sys.placeOrder(u.createOrder(items(MILK, 1, BREAD, 1)), T9);
        check(b.getStatus() == OrderStatus.DELIVERED, "второй заказ принят");
        check(b.getAssembledAt() == T9 + 180, "кладовщик собирает второй заказ после первого");
        check(b.getDeliveredAt() == T9 + 510 + 270, "второй заказ ждёт возвращения курьера");
    }

    static void testTwoCouriersInParallel() {
        DeliverySystem sys = new DeliverySystem();
        sys.addWarehouse(staffedWarehouse(1, new Location(1, 1), 2));
        User u = new User(1, "Иван", new Location(4, 5));
        sys.registerUser(u);
        Order a = sys.placeOrder(u.createOrder(items(MILK, 1)), T9);
        Order b = sys.placeOrder(u.createOrder(items(MILK, 1)), T9);
        check(a.getCourier() != b.getCourier(), "заказы распределены на разных курьеров");
    }

    static void testMissingItems() {
        DeliverySystem sys = new DeliverySystem();
        Warehouse w = staffedWarehouse(1, new Location(1, 1), 1);
        sys.addWarehouse(w);
        User u = new User(1, "Иван", new Location(4, 5));
        sys.registerUser(u);

        User acceptingUser = new User(1, "Иван", new Location(4, 5), 2);
        sys.registerUser(acceptingUser);
        Order ok = sys.placeOrder(acceptingUser.createOrder(items(MILK, 30, EGGS, 2)), T9);
        check(ok.getStatus() == OrderStatus.DELIVERED, "частичный заказ выполнен");
        check(ok.getAccepted().size() == 1 && ok.getAccepted().get(MILK) == 20, "в заказ попало только то, что есть");
        check(w.getStock(MILK) == 0, "сток молока обнулился");

        Warehouse w2 = staffedWarehouse(2, new Location(1, 1), 1);
        DeliverySystem sys2 = new DeliverySystem();
        sys2.addWarehouse(w2);
        User decliningUser = new User(1, "Иван", new Location(4, 5));
        sys2.registerUser(decliningUser);
        Order no = sys2.placeOrder(decliningUser.createOrder(items(MILK, 30)), T9);
        check(no.getStatus() == OrderStatus.CANCELLED, "клиент отказался");
        check(w2.getStock(MILK) == 20, "при отказе сток не изменился");

        Order none = sys2.placeOrder(decliningUser.createOrder(items(EGGS, 1)), T9);
        check(none.getStatus() == OrderStatus.REJECTED, "нет ни одного товара — заказ отклонён");
    }

    static void testWarehouseChoice() {
        DeliverySystem sys = new DeliverySystem();
        Warehouse far = staffedWarehouse(1, new Location(1, 1), 1);
        Warehouse near = staffedWarehouse(2, new Location(50, 50), 1);
        sys.addWarehouse(far);
        sys.addWarehouse(near);
        User u = new User(1, "Ольга", new Location(48, 48));
        sys.registerUser(u);
        Order o = sys.placeOrder(u.createOrder(items(MILK, 1)), T9);
        check(o.getWarehouse() == near, "выбран склад, доставляющий быстрее");
    }

    static void testWorkingHours() {
        Warehouse day = new Warehouse(1, "Дневной", new Location(1, 1), 8, 22, new Random(1));
        Warehouse always = staffedWarehouse(2, new Location(60, 60), 1);
        check(day.isOpen(T9) && !day.isOpen(TimeUtil.at(0, 3, 0)) && !day.isOpen(TimeUtil.at(0, 22, 0)), "часы работы");
        check(day.assignShift(new Picker(1, "x"), 2, TimeUtil.at(0, 3, 0)) == ShiftResult.REJECTED_CLOSED,
                "ночью смену не выдать");
        check(day.assignShift(new Picker(2, "y"), 20, T9) == ShiftResult.REJECTED_TOO_LONG,
                "смена не может выходить за закрытие склада");

        day.orderFromSupplier(supplier(), MILK, 5);
        day.assignShift(new Picker(3, "p"), 4, T9);
        day.assignShift(new Courier(4, "c"), 4, T9);
        DeliverySystem sys = new DeliverySystem();
        sys.addWarehouse(day);
        sys.addWarehouse(always);
        User u = new User(1, "Иван", new Location(2, 2)); 
        sys.registerUser(u);
        Order openNow = sys.placeOrder(u.createOrder(items(MILK, 1)), T9);
        check(openNow.getWarehouse() == day, "днём ближний склад работает и выбран");
        long t = TimeUtil.at(0, 14, 0);
        always.assignShift(new Picker(77, "late"), 4, t);
        always.assignShift(new Courier(78, "lateC"), 4, t);
        Order later = sys.placeOrder(u.createOrder(items(MILK, 1)), t);
        check(later.getStatus() == OrderStatus.DELIVERED && later.getWarehouse() == always,
                "если у склада нет людей, заказ уходит на другой");

        DeliverySystem nightSys = new DeliverySystem();
        nightSys.addWarehouse(day);
        nightSys.registerUser(u);
        Order night = nightSys.placeOrder(u.createOrder(items(MILK, 1)), TimeUtil.at(0, 3, 0));
        check(night.getStatus() == OrderStatus.REJECTED, "ночью закрытый склад заказ не берёт");
    }

    static void testNoShowFine() {
        Warehouse w = new Warehouse(1, "W", new Location(1, 1), new Random(5));
        Courier lazy = new Courier(1, "Прогульщик", 1.0);
        check(w.assignShift(lazy, 8, T9) == ShiftResult.NO_SHOW, "курьер не явился");
        check(lazy.getFines() == Warehouse.NO_SHOW_FINE, "назначен штраф");
        check(!lazy.hasActiveShift(), "смена не началась");

        Courier reliable = new Courier(2, "Надёжный", 0.0);
        check(w.assignShift(reliable, 8, T9) == ShiftResult.STARTED, "курьер явился");

        Warehouse w2 = new Warehouse(2, "W2", new Location(1, 1), new Random(5));
        Courier c = new Courier(3, "С штрафом", 0.0);
        c.fine(500);
        w2.assignShift(c, 2, T9);
        check(c.finishShift(T9 + 2 * TimeUtil.HOUR) == 100, "600 − 500 штрафа = 100");
    }

    static void testEncapsulation() {
        Class<?>[] classes = {User.class, Courier.class, Picker.class, Worker.class, Warehouse.class,
                Supplier.class, Order.class, Location.class, Product.class};
        for (Class<?> c : classes) {
            for (Field f : c.getDeclaredFields()) {
                boolean allowed = Modifier.isPrivate(f.getModifiers())
                        || (Modifier.isStatic(f.getModifiers()) && Modifier.isFinal(f.getModifiers()));
                check(allowed, "поле " + c.getSimpleName() + "." + f.getName() + " должно быть private");
            }
        }
        check(Modifier.isAbstract(Worker.class.getModifiers()), "Worker — абстрактный класс");
        check(new Courier(1, "a") instanceof Worker && new Picker(2, "b") instanceof Worker, "наследование");
    }

    public static void main(String[] args) {
        testSupplier();
        testShiftAndPay();
        testDeliveryTiming();
        testCourierBusy();
        testTwoCouriersInParallel();
        testMissingItems();
        testWarehouseChoice();
        testWorkingHours();
        testNoShowFine();
        testEncapsulation();
        System.out.println("Все проверки пройдены: " + passed);
    }
}
