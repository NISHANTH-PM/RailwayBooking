package railway.trains;

import railway.exceptions.SeatUnavailableException;

public class Coach {
    private final CoachType type;
    private final boolean[][] seats; // seats[seat][leg]; leg i runs from station i to i+1

    public Coach(CoachType type, int stationCount) {
        this.type = type;
        this.seats = new boolean[type.getCapacity()][stationCount - 1];
    }

    /** Synchronized so concurrent counters can never oversell. Stations are route indexes. */
    public synchronized int bookSeat(int from, int to) throws SeatUnavailableException {
        for (int i = 0; i < seats.length; i++) {
            if (isFree(i, from, to)) {
                for (int leg = from; leg < to; leg++) seats[i][leg] = true;
                return i + 1;
            }
        }
        throw new SeatUnavailableException("No seats left in " + type.getDisplayName() + " for this section");
    }

    public synchronized void releaseSeat(int seatNo, int from, int to) {
        if (seatNo < 1 || seatNo > seats.length) return;
        for (int leg = from; leg < to; leg++) seats[seatNo - 1][leg] = false;
    }

    private boolean isFree(int seat, int from, int to) {
        for (int leg = from; leg < to; leg++)
            if (seats[seat][leg]) return false;
        return true;
    }

    /** Seats free for the whole section from -> to. */
    public synchronized int getAvailable(int from, int to) {
        int count = 0;
        for (int i = 0; i < seats.length; i++)
            if (isFree(i, from, to)) count++;
        return count;
    }

    public CoachType getType() { return type; }

    public synchronized String seatMap(int from, int to) {
        boolean[] taken = new boolean[seats.length];
        for (int i = 0; i < seats.length; i++) taken[i] = !isFree(i, from, to);
        return SeatMapBuilder.build(type, taken);
    }
}
