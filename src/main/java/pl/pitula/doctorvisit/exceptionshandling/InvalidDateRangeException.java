package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;
import java.time.LocalDate;

@Getter
public class InvalidDateRangeException extends RuntimeException {
    private final LocalDate dateFrom;
    private final LocalDate dateTo;

    public InvalidDateRangeException(LocalDate dateFrom, LocalDate dateTo) {
        super(dateFrom + "" + dateTo + " Date from cannot be after date to!");
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
    }
}
