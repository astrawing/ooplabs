public class Picker extends Worker {
    public static final long SECONDS_PER_POSITION = 45;

    public Picker(int id, String name) {
        super(id, name);
    }

    @Override
    public String getRole() {
        return "Кладовщик";
    }

    public static long assemblySeconds(int positions) {
        return positions * SECONDS_PER_POSITION;
    }
}
