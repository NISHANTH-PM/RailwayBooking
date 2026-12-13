package railway.booking;

import railway.exceptions.InvalidPNRException;
import railway.exceptions.SeatUnavailableException;
import railway.trains.CoachType;
import railway.trains.Train;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BookingService {
    private final Map<String, Ticket> bookings = new ConcurrentHashMap<>();
    private final Map<String, Train> pnrToTrain = new ConcurrentHashMap<>();

    /** String parsing for station code verification. */
    public static String normalizeStation(String code) {
        if (code == null) throw new IllegalArgumentException("Station code is null");
        String c = code.trim().toUpperCase();
        if (!c.matches("[A-Z]{2,5}"))
            throw new IllegalArgumentException("Invalid station code: '" + code + "'");
        return c;
    }

    public Ticket book(Train train, CoachType type, String passenger, String from, String to)
            throws SeatUnavailableException {
        String f = normalizeStation(from), t = normalizeStation(to);
        int fi = train.indexOf(f), ti = train.indexOf(t);
        if (fi < 0 || ti < 0)
            throw new IllegalArgumentException("Station not on route of " + train.getName());
        if (fi >= ti)
            throw new IllegalArgumentException("Destination must come after source on this train's route");
        int km = train.getKm(ti) - train.getKm(fi); // predefined distance

        int seat = train.getCoach(type).bookSeat(fi, ti);
        String pnr = PNRGenerator.generate();
        Ticket ticket;
        switch (type) {
            case AC_FIRST:  ticket = new AC1Tier(pnr, passenger, f, t, km, seat); break;
            case AC_SECOND: ticket = new AC2Tier(pnr, passenger, f, t, km, seat); break;
            case SLEEPER:   ticket = new Sleeper(pnr, passenger, f, t, km, seat); break;
            default:        ticket = new GeneralTicket(pnr, passenger, f, t, km, seat);
        }
        ticket.setTrainInfo(train.getNumber() + " " + train.getName());
        bookings.put(pnr, ticket);
        pnrToTrain.put(pnr, train);
        return ticket;
    }

    /** Cancels a ticket and returns the refund amount. */
    public double cancel(String pnr) throws InvalidPNRException {
        if (pnr == null || !pnr.trim().toUpperCase().matches("PNR\\d{8}"))
            throw new InvalidPNRException("Malformed PNR: " + pnr);
        String key = pnr.trim().toUpperCase();
        Ticket t = bookings.remove(key);
        Train train = pnrToTrain.remove(key);
        if (t == null || train == null) throw new InvalidPNRException("No booking found for PNR " + pnr);
        train.getCoach(t.getCoachType()).releaseSeat(t.getSeatNo(),
                train.indexOf(t.getFromStation()), train.indexOf(t.getToStation()));
        Refundable handler = (t instanceof AC1Tier || t instanceof AC2Tier)
                ? new PremiumCancellationHandler() : new EconomyCancellationHandler();
        return handler.calculateRefund(t);
    }

    public int totalBookings() { return bookings.size(); }
    public Collection<Ticket> getAllBookings() { return bookings.values(); }
}