package railway.booking;

import railway.trains.CoachType;

public class Sleeper extends Ticket {
    public Sleeper(String pnr, String name, String from, String to, int km, int seatNo) {
        super(pnr, name, from, to, km, CoachType.SLEEPER, seatNo);
    }
    @Override
    public double calculateFare() {
        return distanceKm * coachType.getRatePerKm() + 50;
    }
}
