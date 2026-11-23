package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class LocationNotFoundException extends RuntimeException {
    private Long id;

    public LocationNotFoundException(Long id) {
        super("Location with id " + id + " not found");
        this.id = id;
    }
}
