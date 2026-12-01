package railway.trains;

import railway.exceptions.SeatUnavailableException;

public class Coach {
    private final CoachType type;
    private final boolean[] seats;
    private int available; // Integer seat availability counter

    public Coach(CoachType type) {
        this.type = type;
        this.seats = new boolean[type.getCapacity()];
        this.available = type.getCapacity();
    }

    /** Synchronized so concurrent counters can never oversell. */
    public synchronized int bookSeat() throws SeatUnavailableException {
        if (available == 0)
            throw new SeatUnavailableException("No seats left in " + type.getDisplayName());
        for (int i = 0; i < seats.length; i++) {
            if (!seats[i]) {
                seats[i] = true;
                available--;
                return i + 1;
            }
        }
        throw new SeatUnavailableException("Seat map inconsistent");
    }

    public synchronized void releaseSeat(int seatNo) {
        if (seatNo >= 1 && seatNo <= seats.length && seats[seatNo - 1]) {
            seats[seatNo - 1] = false;
            available++;
        }
    }

    public synchronized int getAvailable() { return available; }
    public CoachType getType() { return type; }
    public synchronized String seatMap() { return SeatMapBuilder.build(type, seats); }
}
