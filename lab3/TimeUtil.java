public final class TimeUtil {
    public static final long MINUTE = 60;
    public static final long HOUR = 3600;
    public static final long DAY = 86400;

    private TimeUtil() {}

    public static long at(int day, int hour, int minute) {
        return day * DAY + hour * HOUR + minute * MINUTE;
    }

    public static long secondOfDay(long time) {
        return time % DAY;
    }

    public static String format(long time) {
        long s = time % DAY;
        return String.format("день %d, %02d:%02d:%02d", time / DAY + 1, s / 3600, s % 3600 / 60, s % 60);
    }
}
