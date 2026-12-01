package railway.trains;

public enum CoachType {
    AC_FIRST("AC First Class", 3.0, 6),
    AC_SECOND("AC Second Class", 2.0, 10),
    SLEEPER("Sleeper", 1.0, 20),
    GENERAL("General", 0.5, 30);

    private final String displayName;
    private final double ratePerKm;
    private final int capacity;

    CoachType(String displayName, double ratePerKm, int capacity) {
        this.displayName = displayName;
        this.ratePerKm = ratePerKm;
        this.capacity = capacity;
    }
    public String getDisplayName() { return displayName; }
    public double getRatePerKm() { return ratePerKm; }
    public int getCapacity() { return capacity; }
}
