package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class PatientNotFoundException extends RuntimeException {
    private final Long patientId;

    public PatientNotFoundException(Long patientId) {
        super("Patient with id " + patientId + " not found");
        this.patientId = patientId;

    }
}
