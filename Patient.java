/** One patient waiting for treatment (immutable input data). */
public class Patient implements Comparable<Patient> {
    private final String id;
    private final String name;
    private final int arrivalMinutes;  // Minutes after midnight: 08:00 is 480
    private final int priority;       // 1 = highest urgency; 5 = lowest
    private final int durationMinutes; // How long this patient's treatment takes

    public Patient(String id, String name, int arrivalMinutes,
                   int priority, int durationMinutes) {
        this.id = id;
        this.name = name;
        this.arrivalMinutes = arrivalMinutes;
        this.priority = priority;
        this.durationMinutes = durationMinutes;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getArrivalMinutes() { return arrivalMinutes; }
    public int getPriority() { return priority; }
    public int getDurationMinutes() { return durationMinutes; }

    /** PROVIDED: convert minutes after midnight to HH:MM, e.g. 485 -> 08:05. */
    public static String formatTime(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    @Override
    public int compareTo(Patient other) {
        // TODO 1: Priority 1 must come BEFORE priority 2, etc.
        // For equal priorities, the EARLIER arrival must come first.
        // If both are equal, use id alphabetically to break the tie.
        int priorityOrder = Integer.compare(priority, other.priority);
        if (priorityOrder != 0) {
            return priorityOrder;
        }

        int arrivalOrder = Integer.compare(arrivalMinutes, other.arrivalMinutes);
        if (arrivalOrder != 0) {
            return arrivalOrder;
        }

        return id.compareTo(other.id);
    }

    @Override
    public String toString() {
        return id + " " + name + " (arrives " + formatTime(arrivalMinutes)
                + ", priority " + priority + ", " + durationMinutes + " min)";
    }
}
