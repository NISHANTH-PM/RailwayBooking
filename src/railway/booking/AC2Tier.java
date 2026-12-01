package railway.booking;

import railway.trains.CoachType;

public class AC2Tier extends Ticket {
    public AC2Tier(String pnr, String name, String from, String to, int km, int seatNo) {
        super(pnr, name, from, to, km, CoachType.AC_SECOND, seatNo);
    }
    @Override
    public double calculateFare() {
        double base = distanceKm * coachType.getRatePerKm() + 100;
        return base * 1.05;
    }
}
