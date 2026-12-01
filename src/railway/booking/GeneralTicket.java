package railway.booking;

import railway.trains.CoachType;

public class GeneralTicket extends Ticket {
    public GeneralTicket(String pnr, String name, String from, String to, int km, int seatNo) {
        super(pnr, name, from, to, km, CoachType.GENERAL, seatNo);
    }
    @Override
    public double calculateFare() {
        return distanceKm * coachType.getRatePerKm();
    }
}
