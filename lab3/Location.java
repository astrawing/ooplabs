public final class Location {
    public static final int MIN = 1;
    public static final int MAX = 100;
    public static final long SECONDS_PER_UNIT = 30;

    private final int x;
    private final int y;

    public Location(int x, int y) {
        if (x < MIN || x > MAX || y < MIN || y > MAX) {
            throw new IllegalArgumentException("Координаты должны быть в диапазоне " + MIN + ".." + MAX);
        }
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public double distanceTo(Location other) {
        return Math.hypot(x - other.x, y - other.y);
    }

    public long walkSeconds(Location other) {
        return (long) Math.ceil(distanceTo(other) * SECONDS_PER_UNIT);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
