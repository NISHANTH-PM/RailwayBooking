package railway.trains;

import java.util.EnumMap;
import java.util.Map;

public class Train {
    private final String number;
    private final String name;
    private final String[] stationCodes;
    private final String[] stationNames;
    private final int[] kmMarks; // cumulative distance from the first station
    private final Map<CoachType, Coach> coaches = new EnumMap<>(CoachType.class);

    public Train(String number, String name, String[] codes, String[] names, int[] kmMarks) {
        this.number = number;
        this.name = name;
        this.stationCodes = codes;
        this.stationNames = names;
        this.kmMarks = kmMarks;
        for (CoachType t : CoachType.values()) coaches.put(t, new Coach(t, codes.length));
    }

    public Coach getCoach(CoachType type) { return coaches.get(type); }
    public String getNumber() { return number; }
    public String getName() { return name; }
    public int getStationCount() { return stationCodes.length; }
    public String getStationCode(int i) { return stationCodes[i]; }
    public String getStationName(int i) { return stationNames[i]; }
    public int getKm(int i) { return kmMarks[i]; }

    /** Returns index of the station code on this route, or -1. */
    public int indexOf(String code) {
        for (int i = 0; i < stationCodes.length; i++)
            if (stationCodes[i].equals(code)) return i;
        return -1;
    }

    public void printRoute() {
        System.out.println("Route of " + number + " " + name + ":");
        for (int i = 0; i < stationCodes.length; i++)
            System.out.printf("  %d. %-5s %-14s (%d km)%n", i + 1, stationCodes[i], stationNames[i], kmMarks[i]);
    }

    public void printAvailability() {
        System.out.println("Train " + number + " " + name + " availability (seats free for the full route):");
        for (Coach c : coaches.values())
            System.out.printf("  %-16s %d/%d%n", c.getType().getDisplayName(),
                    c.getAvailable(0, stationCodes.length - 1), c.getType().getCapacity());
    }
}