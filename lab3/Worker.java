import java.util.Random;

public abstract class Worker {
    public static final int HOURLY_RATE = 300;

    private final int id;
    private final String name;

    private Warehouse warehouse;   
    private boolean onShift;
    private long shiftStart;
    private long shiftEnd;
    private long busyUntil;      
    private long fines;           
    private long totalEarned;

    protected Worker(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public abstract String getRole();

    public boolean willShowUp(Random random) {
        return true;
    }

    public boolean hasActiveShift() {
        return onShift;
    }

    public boolean isOnShift(long time) {
        return onShift && time >= shiftStart && time < shiftEnd;
    }

    public long getShiftEnd() {
        return shiftEnd;
    }

    public long getBusyUntil() {
        return busyUntil;
    }

    public long getTotalEarned() {
        return totalEarned;
    }

    public long getFines() {
        return fines;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void fine(long amount) {
        fines += amount;
    }

    void beginShift(Warehouse warehouse, long start, long end) {
        this.warehouse = warehouse;
        this.shiftStart = start;
        this.shiftEnd = end;
        this.onShift = true;
    }

    long earliestStart(long from, long duration) {
        if (!onShift) {
            return -1;
        }
        long start = Math.max(from, Math.max(busyUntil, shiftStart));
        return start + duration <= shiftEnd ? start : -1;
    }

    void occupyUntil(long time) {
        busyUntil = Math.max(busyUntil, time);
    }

    public long finishShift(long now) {
        if (!onShift) {
            throw new IllegalStateException("Нет активной смены");
        }
        if (now < shiftEnd) {
            throw new IllegalStateException("Смена ещё не закончилась");
        }
        long gross = (shiftEnd - shiftStart) * HOURLY_RATE / TimeUtil.HOUR;
        long payout = Math.max(0, gross - fines);
        fines = Math.max(0, fines - gross);
        totalEarned += payout;
        onShift = false;
        warehouse = null;
        return payout;
    }

    @Override
    public String toString() {
        return getRole() + " " + name + " (id=" + id + ")";
    }
}
