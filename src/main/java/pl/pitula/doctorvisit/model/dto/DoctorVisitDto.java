package pl.pitula.doctorvisit.model.dto;
import pl.pitula.doctorvisit.model.Visit;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record DoctorVisitDto(String patientName, LocalDate visitDate, LocalTime visitTime, String reason) {

    public DoctorVisitDto(String patientFirstName, String patientLastName, LocalDateTime startDate, String reason) {
        this(patientFirstName + " " + patientLastName,
                startDate.toLocalDate(),
                startDate.toLocalTime(),
                reason);
    }

    public static DoctorVisitDto toDto(Visit visit) {
        return new DoctorVisitDto(
                visit.getPatient().getFirstName() + " " + visit.getPatient().getLastName(),
                visit.getStartDate().toLocalDate(),
                visit.getStartDate().toLocalTime(),
                visit.getReason());
    }
}
