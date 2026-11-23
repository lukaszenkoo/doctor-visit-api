package pl.pitula.doctorvisit.exceptionshandling;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalTime;

@AllArgsConstructor
@Getter
public class VisitTimeOutOfRangeException extends RuntimeException {

    private final LocalTime visitStartTime;
    private final LocalTime visitEndTime;
    private final LocalTime startLimit;
    private final LocalTime endLimit;
    private final String message;
}

