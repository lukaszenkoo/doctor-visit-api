package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class DoctorNotAvailableAtLocationException extends RuntimeException {
    private final Long locationId;

    public DoctorNotAvailableAtLocationException(Long locationId) {
        super("Doctor is not available in locationId " + locationId);
        this.locationId = locationId;
    }
}
