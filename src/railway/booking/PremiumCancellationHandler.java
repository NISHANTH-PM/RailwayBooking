package railway.booking;

/** AC classes: 80% refund. */
public class PremiumCancellationHandler implements Refundable {
    @Override
    public double calculateRefund(Ticket t) { return t.calculateFare() * 0.80; }
}
