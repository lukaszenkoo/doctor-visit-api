package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class PatientUnavailableException extends RuntimeException{
    private final Long patientId;

    public PatientUnavailableException(Long patientId) {
        super(patientId + " Patient is not available at the selected time, probably has another visit scheduled");
        this.patientId = patientId;
    }
}
