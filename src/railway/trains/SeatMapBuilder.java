package railway.trains;

/** Builds a text seat layout using StringBuilder. */
public class SeatMapBuilder {
    public static String build(CoachType type, boolean[] seats) {
        StringBuilder sb = new StringBuilder();
        sb.append(type.getDisplayName()).append(" seat map (X = booked)\n");
        for (int i = 0; i < seats.length; i++) {
            sb.append('[').append(String.format("%02d", i + 1)).append(':')
              .append(seats[i] ? 'X' : '_').append(']');
            sb.append((i + 1) % 5 == 0 ? "\n" : " ");
        }
        return sb.toString();
    }
}
