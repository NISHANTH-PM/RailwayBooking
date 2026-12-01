package railway.booking;

import railway.trains.CoachType;

public class AC1Tier extends Ticket {
    public AC1Tier(String pnr, String name, String from, String to, int km, int seatNo) {
        super(pnr, name, from, to, km, CoachType.AC_FIRST, seatNo);
    }
    @Override
    public double calculateFare() {
        double base = distanceKm * coachType.getRatePerKm() + 200; // reservation charge
        return base * 1.05; // 5% GST
    }
}
