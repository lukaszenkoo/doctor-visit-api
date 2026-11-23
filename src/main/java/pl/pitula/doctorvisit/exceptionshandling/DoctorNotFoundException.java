package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class DoctorNotFoundException extends RuntimeException {
    private final Long doctorId;

    public DoctorNotFoundException(Long doctorId) {
        super("Doctor with id " + doctorId + " not found");
        this.doctorId = doctorId;
    }
}
