package railway.booking;

/** Sleeper: 60% refund, General: 25% refund. */
public class EconomyCancellationHandler implements Refundable {
    @Override
    public double calculateRefund(Ticket t) {
        double pct = (t instanceof Sleeper) ? 0.60 : 0.25;
        return t.calculateFare() * pct;
    }
}
