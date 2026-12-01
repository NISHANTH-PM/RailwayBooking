# Smart Railway Ticket Booking & Reservation Simulator
Build & run:
    mkdir out && javac -d out $(find src -name "*.java")
    java -cp out railway.Main
Packages: railway.booking, railway.trains, railway.exceptions (+ railway.Main)
Concepts: abstract class Ticket (AC1Tier, AC2Tier, Sleeper, GeneralTicket), interface Refundable,
enum CoachType, PNR generator, StringBuilder seat map, custom exceptions, synchronized multithreaded counters.
