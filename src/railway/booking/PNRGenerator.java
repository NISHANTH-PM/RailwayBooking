package railway.booking;

import java.util.concurrent.atomic.AtomicLong;

public class PNRGenerator {
    private static final AtomicLong counter = new AtomicLong(10000000L);
    public static String generate() { return "PNR" + counter.incrementAndGet(); }
}
