import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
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
        // TODO 2: Complete the simulation.
        // Keep going while there are unarrived patients OR waiting patients.
        // If no one is waiting, jump the clock forward to the next arrival.
        // Add every patient whose arrival is <= currentMinutes to waiting.
        // Select ONE patient (highest urgency), record start/end, advance clock.
        // Treatments are NEVER interrupted by a later arrival.
        //IM IMPlEMENTING A SECOND DOCTOR
        while (nextArrivalIndex < arrivals.size() || !waiting.isEmpty()) {
            int doctor;
            if (doctorFreeMinutes[1] < doctorFreeMinutes[0]) {
                doctor = 1;
            } else {
                doctor = 0;
            }
            currentMinutes = doctorFreeMinutes[doctor];
            while (nextArrivalIndex < arrivals.size() && arrivals.get(nextArrivalIndex).getArrivalMinutes() <= currentMinutes)
            {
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
        // TODO 3: Times are integer minutes since midnight.
        // Patient.formatTime(...) already formats them for display.
        // TreatmentRecord.getWaitMinutes() already calculates waiting time.
        // For each treatment, show patient ID/name, urgency,
        // arrival time, treatment start/end, and minutes spent waiting.
        for (int i = 0; i<completed.size(); i++) {
            TreatmentRecord tr = completed.get(i);
            Patient p = tr.getPatient();
            System.out.println(p.getName()+" "+"("+p.getId()+")"+" | Urgency: "+p.getPriority());
            System.out.println("Arrived: "+formatTime(p.getArrivalMinutes())+" | Treated: "+formatTime(tr.getStartMinutes())+" - "+formatTime(tr.getEndMinutes())+" | Waited: " +tr.getWaitMinutes()+" minutes");
            System.out.println();
        }
    }
    public static String formatTime(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60); //copied from other file of starter code
    }

    /** Print total treated, average wait (minutes), and longest wait (minutes). */
    public static void printSummary(List<TreatmentRecord> completed) {
         // TODO 4: Handle an empty completed list without dividing by zero.
        int maxWait = Integer.MIN_VALUE;
        Patient maxWaiter = null;
        int totalWait = 0;
        for(TreatmentRecord tr : completed)
        {
            Patient info = tr.getPatient();
            if(tr.getWaitMinutes()>maxWait)
            {
               maxWait = tr.getWaitMinutes();
               maxWaiter = info; 
            }
            totalWait+=tr.getWaitMinutes();
        }
        if (!completed.isEmpty())
        {
            System.out.println(""+completed.size()+" total patients treated. \nAverage wait time: "+(totalWait/completed.size())+" minutess. "+maxWaiter.getName()+" ("+maxWaiter.getId()+") had the longest wait time: "+maxWait+" minutes.");
        }      
        }
}
