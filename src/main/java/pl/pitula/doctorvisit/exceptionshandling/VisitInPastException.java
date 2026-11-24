package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class VisitInPastException extends RuntimeException {
    private final LocalDateTime visitStart;

    public VisitInPastException(LocalDateTime visitStart) {
        super("Visit cannot be booked in past " + visitStart);
        this.visitStart = visitStart;
    }
}
