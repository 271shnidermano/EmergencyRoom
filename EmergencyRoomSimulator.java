import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/** Event-driven, non-preemptive simulator with two doctors. */
public class EmergencyRoomSimulator {
    /**
     * The incoming list is sorted by ARRIVAL time (PatientFile handles this).
     * Return a list of completed treatments in the order they took place.
     */
    public static List<TreatmentRecord> run(List<Patient> arrivals) {
        PriorityQueue<Patient> waiting = new PriorityQueue<>();
        List<TreatmentRecord> completed = new ArrayList<>();
        int nextArrivalIndex = 0;
        int currentMinutes = arrivals.isEmpty() ? 0 : arrivals.get(0).getArrivalMinutes();
        int[] doctorFreeMinutes = { currentMinutes, currentMinutes };

        // Keep going while there are unarrived patients OR waiting patients.
        // If no one is waiting, move the available doctor forward to the next arrival.
        // Add every patient whose arrival is <= currentMinutes to waiting.
        // Select ONE patient (highest urgency), record start/end, advance clock.
        // Treatments are NEVER interrupted by a later arrival.
        while (nextArrivalIndex < arrivals.size() || !waiting.isEmpty()) {
            int doctor = doctorFreeMinutes[1] < doctorFreeMinutes[0] ? 1 : 0;
            currentMinutes = doctorFreeMinutes[doctor];

            while (nextArrivalIndex < arrivals.size()
                    && arrivals.get(nextArrivalIndex).getArrivalMinutes() <= currentMinutes) {
                waiting.offer(arrivals.get(nextArrivalIndex));
                nextArrivalIndex++;
            }

            if (waiting.isEmpty()) {
                doctorFreeMinutes[doctor] = arrivals.get(nextArrivalIndex).getArrivalMinutes();
                continue;
            }

            Patient next = waiting.poll();
            int start = currentMinutes;
            int end = start + next.getDurationMinutes();
            completed.add(new TreatmentRecord(next, start, end));
            doctorFreeMinutes[doctor] = end;
        }
        return completed;
    }

    /** Print each completed treatment in chronological treatment order.
     * Use the provided Patient.formatTime(int) to display HH:MM times. */
    public static void printReport(List<TreatmentRecord> completed) {
        // Times are integer minutes since midnight.
        // Patient.formatTime(...) already formats them for display.
        // TreatmentRecord.getWaitMinutes() already calculates waiting time.
        // For each treatment, show patient ID/name, urgency,
        // arrival time, treatment start/end, and minutes spent waiting.
        for (TreatmentRecord treatment : completed) {
            Patient patient = treatment.getPatient();
            System.out.println(patient.getName() + " (" + patient.getId()
                    + ") | Urgency: " + patient.getPriority());
            System.out.println("Arrived: " + Patient.formatTime(patient.getArrivalMinutes())
                    + " | Treated: " + Patient.formatTime(treatment.getStartMinutes())
                    + " - " + Patient.formatTime(treatment.getEndMinutes())
                    + " | Waited: " + treatment.getWaitMinutes() + " minutes");
            System.out.println();
        }
    }

    /** Print total treated, average wait (minutes), and longest wait (minutes). */
    public static void printSummary(List<TreatmentRecord> completed) {
        if (completed.isEmpty()) {
            System.out.println("No patients treated.");
            return;
        }

        int totalWait = 0;
        TreatmentRecord longestWait = completed.get(0);
        for (TreatmentRecord treatment : completed) {
            totalWait += treatment.getWaitMinutes();
            if (treatment.getWaitMinutes() > longestWait.getWaitMinutes()) {
                longestWait = treatment;
            }
        }

        double averageWait = (double) totalWait / completed.size();
        Patient patient = longestWait.getPatient();
        System.out.println(completed.size() + " total patients treated.");
        System.out.println("Average wait time: " + averageWait + ". "
                + patient.getName() + " (" + patient.getId()
                + ") had the longest wait time: " + longestWait.getWaitMinutes()
                + " minutes.");
    }
}
