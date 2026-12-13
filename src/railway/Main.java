package railway;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import railway.booking.*;
import railway.exceptions.*;
import railway.trains.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static Train[] trains;

    public static void main(String[] args) {
        trains = new Train[] {
            new Train("12607", "Lalbagh Express",
                new String[] {"SBC", "KPD", "AJJ", "MAS"},
                new String[] {"Bengaluru", "Katpadi", "Arakkonam", "Chennai"},
                new int[] {0, 210, 290, 358}),
            new Train("12627", "Karnataka Express",
                new String[] {"SBC", "ATP", "KRNT", "SC"},
                new String[] {"Bengaluru", "Anantapur", "Kurnool", "Secunderabad"},
                new int[] {0, 205, 360, 620})
        };
        BookingService service = new BookingService();

        while (true) {
            System.out.println("\n===== Smart Railway Booking =====");
            System.out.println("1. View seat availability");
            System.out.println("2. Book a ticket");
            System.out.println("3. Cancel a ticket (by PNR)");
            System.out.println("4. View seat map");
            System.out.println("5. View all bookings");
            System.out.println("6. Simulate concurrent booking counters");
            System.out.println("0. Exit");
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1: for (Train t : trains) { t.printRoute(); t.printAvailability(); System.out.println(); } break;
                case 2: bookTicket(service); break;
                case 3: cancelTicket(service); break;
                case 4: {
                    Train tr = pickTrain();
                    if (tr == null) break;
                    int[] section = pickSection(tr);
                    if (section == null) break;
                    CoachType ct = pickCoach();
                    if (ct != null) {
                        System.out.println(tr.getStationName(section[0]) + " -> " + tr.getStationName(section[1]));
                        System.out.println(tr.getCoach(ct).seatMap(section[0], section[1]));
                    }
                    break;
                }
                case 5: listBookings(service); break;
                case 6: simulate(service); break;
                case 0: System.out.println("Thank you. Goodbye!"); return;
                default: System.out.println("Invalid choice, try again.");
            }
        }
    }

    private static void bookTicket(BookingService service) {
        Train train = pickTrain();
        if (train == null) return;
        int[] section = pickSection(train);
        if (section == null) return;
        int from = section[0], to = section[1];
        CoachType type = pickCoach();
        if (type == null) return;
        System.out.print("Passenger name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Name cannot be empty."); return; }
        try {
            Ticket t = service.book(train, type, name, train.getStationCode(from), train.getStationCode(to));
            System.out.println("Booking confirmed!\n" + t);
        } catch (SeatUnavailableException e) {
            System.out.println("Booking failed: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid input: " + e.getMessage());
        }
    }

    private static void cancelTicket(BookingService service) {
        System.out.print("Enter PNR: ");
        String pnr = sc.nextLine();
        try {
            double refund = service.cancel(pnr);
            System.out.printf("Ticket cancelled. Refund: Rs.%.2f%n", refund);
        } catch (InvalidPNRException e) {
            System.out.println("Cancellation failed: " + e.getMessage());
        }
    }

    private static void listBookings(BookingService service) {
        if (service.totalBookings() == 0) { System.out.println("No bookings yet."); return; }
        for (Ticket t : service.getAllBookings()) System.out.println(t);
    }

    private static void simulate(BookingService service) {
        Train train = pickTrain();
        if (train == null) return;
        int[] section = pickSection(train);
        if (section == null) return;
        CoachType type = pickCoach();
        if (type == null) return;
        int counters = readInt("Number of counters (threads): ");
        if (counters <= 0) { System.out.println("Value must be positive."); return; }

        System.out.println("Enter customer names, one per line (blank line to finish):");
        List<String> names = new ArrayList<>();
        while (true) {
            System.out.print("  Customer " + (names.size() + 1) + ": ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) break;
            names.add(name);
        }
        if (names.isEmpty()) { System.out.println("No customers entered."); return; }
        counters = Math.min(counters, names.size()); // no idle counters

        // Deal customers to counters in turn
        List<List<String>> queues = new ArrayList<>();
        for (int i = 0; i < counters; i++) queues.add(new ArrayList<>());
        for (int i = 0; i < names.size(); i++) queues.get(i % counters).add(names.get(i));

        AtomicInteger ok = new AtomicInteger(), fail = new AtomicInteger();
        CountDownLatch startSignal = new CountDownLatch(1);
        Thread[] threads = new Thread[counters];
        for (int i = 0; i < counters; i++) {
            threads[i] = new Thread(new BookingCounter("Counter-" + (i + 1), service, train, type,
                    train.getStationCode(section[0]), train.getStationCode(section[1]),
                    queues.get(i), startSignal, ok, fail));
            threads[i].start();
        }
        startSignal.countDown();
        for (Thread t : threads) {
            try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        System.out.println("Successful: " + ok + ", Failed: " + fail);
    }

    /** Returns {fromIndex, toIndex}, or null if the choice is invalid. */
    private static int[] pickSection(Train train) {
        train.printRoute();
        int from = readInt("Select boarding station (number): ") - 1;
        int to = readInt("Select destination station (number): ") - 1;
        if (from < 0 || to < 0 || from >= train.getStationCount() || to >= train.getStationCount()) {
            System.out.println("Invalid station selection."); return null;
        }
        if (from >= to) { System.out.println("Destination must come after boarding station."); return null; }
        return new int[] {from, to};
    }

    private static Train pickTrain() {
        System.out.println("Select train:");
        for (int i = 0; i < trains.length; i++)
            System.out.printf("  %d. %s %s (%s -> %s)%n", i + 1, trains[i].getNumber(), trains[i].getName(),
                    trains[i].getStationName(0), trains[i].getStationName(trains[i].getStationCount() - 1));
        int c = readInt("Train choice: ");
        if (c < 1 || c > trains.length) { System.out.println("Invalid train."); return null; }
        return trains[c - 1];
    }

    private static CoachType pickCoach() {
        CoachType[] types = CoachType.values();
        System.out.println("Select coach:");
        for (int i = 0; i < types.length; i++)
            System.out.printf("  %d. %s (Rs.%.1f/km)%n", i + 1, types[i].getDisplayName(), types[i].getRatePerKm());
        int c = readInt("Coach choice: ");
        if (c < 1 || c > types.length) { System.out.println("Invalid coach."); return null; }
        return types[c - 1];
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try { return Integer.parseInt(line); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }
}