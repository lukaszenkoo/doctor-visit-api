package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class DoctorUnavailableException extends RuntimeException {
    private final Long doctorId;

    public DoctorUnavailableException(Long doctorId) {
        super("Doctor with id " + doctorId + " is not available at the selected time, probably has another visit scheduled");
        this.doctorId = doctorId;
    }
}
