package railway.booking;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import railway.exceptions.SeatUnavailableException;
import railway.trains.CoachType;
import railway.trains.Train;

/** A booking counter (thread) serving its own queue of customers, competing for shared seats. */
public class BookingCounter implements Runnable {
    private final String name;
    private final BookingService service;
    private final Train train;
    private final CoachType type;
    private final String from, to;
    private final List<String> customers;
    private final CountDownLatch startSignal;
    private final AtomicInteger success, failed;

    public BookingCounter(String name, BookingService service, Train train, CoachType type,
                          String from, String to, List<String> customers, CountDownLatch startSignal,
                          AtomicInteger success, AtomicInteger failed) {
        this.name = name; this.service = service; this.train = train; this.type = type;
        this.from = from; this.to = to; this.customers = customers; this.startSignal = startSignal;
        this.success = success; this.failed = failed;
    }

    @Override
    public void run() {
        try {
            startSignal.await(); // all counters open at the same moment
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        for (String customer : customers) {
            try {
                Ticket t = service.book(train, type, customer, from, to);
                success.incrementAndGet();
                System.out.println(name + " booked seat " + t.getSeatNo() + " for " + customer + " (" + t.getPnr() + ")");
            } catch (SeatUnavailableException e) {
                failed.incrementAndGet();
                System.out.println(name + " FAILED for " + customer + ": " + e.getMessage());
            }
        }
    }
}