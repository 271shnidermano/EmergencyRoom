/** Completed treatment: the patient, treatment start, and treatment end. */
public class TreatmentRecord {
    private final Patient patient;
    private final int startMinutes; // Clock time as minutes since midnight
    private final int endMinutes;   // Clock time as minutes since midnight

    public TreatmentRecord(Patient patient, int startMinutes, int endMinutes) {
        this.patient = patient;
        this.startMinutes = startMinutes;
        this.endMinutes = endMinutes;
    }

    public Patient getPatient() { return patient; }
    public int getStartMinutes() { return startMinutes; }
    public int getEndMinutes() { return endMinutes; }
    public int getWaitMinutes() { return startMinutes - patient.getArrivalMinutes(); }
}
