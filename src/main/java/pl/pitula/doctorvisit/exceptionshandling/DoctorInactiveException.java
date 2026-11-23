package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class DoctorInactiveException extends RuntimeException {
    private final Long doctorId;

    public DoctorInactiveException(Long doctorId) {
        super("Doctor with id " + doctorId + " is no longer active");
        this.doctorId = doctorId;
    }
}
