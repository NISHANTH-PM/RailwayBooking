package railway.booking;

import railway.trains.CoachType;

public abstract class Ticket {
    protected final String pnr;
    protected final String passengerName;
    protected final String fromStation;
    protected final String toStation;
    protected final int distanceKm;
    protected final CoachType coachType;
    protected final int seatNo;
    private String trainInfo = "";

    protected Ticket(String pnr, String passengerName, String from, String to,
                     int distanceKm, CoachType coachType, int seatNo) {
        this.pnr = pnr; this.passengerName = passengerName;
        this.fromStation = from; this.toStation = to;
        this.distanceKm = distanceKm; this.coachType = coachType; this.seatNo = seatNo;
    }

    /** Resolved at runtime (dynamic method dispatch). */
    public abstract double calculateFare();

    public String getPnr() { return pnr; }
    public String getFromStation() { return fromStation; }
    public String getToStation() { return toStation; }
    public CoachType getCoachType() { return coachType; }
    public int getSeatNo() { return seatNo; }
    public void setTrainInfo(String trainInfo) { this.trainInfo = trainInfo; }

    @Override
    public String toString() {
        return String.format("%s | PNR %s | %s | %s->%s (%d km) | %s seat %d | Fare Rs.%.2f",
                trainInfo, pnr, passengerName, fromStation, toStation, distanceKm,
                coachType.getDisplayName(), seatNo, calculateFare());
    }
}