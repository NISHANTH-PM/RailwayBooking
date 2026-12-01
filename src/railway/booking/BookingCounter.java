package railway.booking;

import railway.exceptions.SeatUnavailableException;
import railway.trains.CoachType;
import railway.trains.Train;

import java.util.concurrent.atomic.AtomicInteger;

/** A booking counter (thread) competing for shared seats. */
public class BookingCounter implements Runnable {
    private final String name;
    private final BookingService service;
    private final Train train;
    private final CoachType type;
    private final int attempts;
    private final AtomicInteger success, failed;

    public BookingCounter(String name, BookingService service, Train train, CoachType type,
                          int attempts, AtomicInteger success, AtomicInteger failed) {
        this.name = name; this.service = service; this.train = train; this.type = type;
        this.attempts = attempts; this.success = success; this.failed = failed;
    }

    @Override
    public void run() {
        String from = train.getStationCode(0);
        String to = train.getStationCode(train.getStationCount() - 1);
        for (int i = 1; i <= attempts; i++) {
            try {
                Ticket t = service.book(train, type, name + "-Passenger" + i, from, to);
                success.incrementAndGet();
                System.out.println(name + " booked seat " + t.getSeatNo() + " (" + t.getPnr() + ")");
            } catch (SeatUnavailableException e) {
                failed.incrementAndGet();
                System.out.println(name + " FAILED: " + e.getMessage());
            }
        }
    }
}
