package pl.pitula.doctorvisit.model.dto;
import pl.pitula.doctorvisit.model.Visit;
import java.time.LocalDate;
import java.time.LocalTime;

public record VisitDto(String doctorName, LocalDate visitDate, LocalTime visitTime,
                        String reason) {

    public static VisitDto toDto(Visit visit) {
        return new VisitDto(visit.getDoctor().getFirstName() + " " + visit.getDoctor().getLastName(),
                visit.getStartDate().toLocalDate(),
                visit.getStartDate().toLocalTime(),
                visit.getReason());

    }
}


