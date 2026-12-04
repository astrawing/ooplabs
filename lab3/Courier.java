import java.util.Random;

public class Courier extends Worker {
    public static final long EXIT_SECONDS = 60;      
    public static final long HANDOVER_SECONDS = 60; 

    private final double noShowProbability;

    public Courier(int id, String name, double noShowProbability) {
        super(id, name);
        if (noShowProbability < 0 || noShowProbability > 1) {
            throw new IllegalArgumentException("Вероятность должна быть от 0 до 1");
        }
        this.noShowProbability = noShowProbability;
    }

    public Courier(int id, String name) {
        this(id, name, 0.0);
    }

    @Override
    public String getRole() {
        return "Курьер";
    }

    @Override
    public boolean willShowUp(Random random) {
        return random.nextDouble() >= noShowProbability;
    }

    public static long deliverySeconds(Location from, Location to) {
        return EXIT_SECONDS + from.walkSeconds(to) + HANDOVER_SECONDS;
    }

    public static long returnSeconds(Location from, Location to) {
        return from.walkSeconds(to);
    }
}
