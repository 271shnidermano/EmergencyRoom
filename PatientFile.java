import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** PROVIDED: Reads and validates the input file, sorted by arrival then ID. */
public class PatientFile {
    public static List<Patient> load(String filename) throws IOException {
        List<Patient> result = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filename))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")
                        || line.equalsIgnoreCase("id,name,arrival,priority,duration")) {
                    continue;
                }
                String[] fields = line.split(",", -1);
                if (fields.length != 5) {
                    throw new IOException("Line " + lineNumber + ": expected 5 comma-separated values");
                }
                try {
                    String id = fields[0].trim();
                    String name = fields[1].trim();
                    String[] time = fields[2].trim().split(":", -1);
                    if (time.length != 2) throw new IllegalArgumentException("time must be HH:MM");
                    int hour = Integer.parseInt(time[0]);
                    int minute = Integer.parseInt(time[1]);
                    int priority = Integer.parseInt(fields[3].trim());
                    int duration = Integer.parseInt(fields[4].trim());
                    if (id.isEmpty() || name.isEmpty() || !ids.add(id)
                            || hour < 0 || hour > 23 || minute < 0 || minute > 59
                            || priority < 1 || priority > 5 || duration <= 0) {
                        throw new IllegalArgumentException("invalid or duplicate patient data");
                    }
                    result.add(new Patient(id, name, hour * 60 + minute, priority, duration));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Line " + lineNumber + ": " + e.getMessage(), e);
                }
            }
        }
        // Deliberately not using Patient.compareTo() here: that compares urgency,
        // whereas this source list must be ordered by arrival time.
        result.sort(Comparator.comparingInt(Patient::getArrivalMinutes).thenComparing(Patient::getId));
        return result;
    }
}
