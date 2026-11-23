package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class VisitNotFoundException extends RuntimeException {
    private final Long id;

    public VisitNotFoundException(Long id) {
        super("Visit with id " + id + " not found");
        this.id = id;
    }
}

