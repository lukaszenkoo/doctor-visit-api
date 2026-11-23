package pl.pitula.doctorvisit.model.mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.pitula.doctorvisit.configuration.VisitDurationProperties;
import pl.pitula.doctorvisit.model.Doctor;
import pl.pitula.doctorvisit.model.Location;
import pl.pitula.doctorvisit.model.Patient;
import pl.pitula.doctorvisit.model.Visit;
import pl.pitula.doctorvisit.model.command.VisitCommand;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class VisitCommandToVisitMapper {

    private final VisitDurationProperties properties;

    public Visit visitCommandToVisit(VisitCommand visitCommand, Doctor doctor, Patient patient, Location location) {
        Visit visit = new Visit();
        LocalDateTime startDateTime = visitCommand.getDate().atTime(visitCommand.getVisitTime());
        int duration = properties.getDuration();
        LocalDateTime endDateTime = startDateTime.plusMinutes(duration);
        visit.setStartDate(startDateTime);
        visit.setEndDate(endDateTime);
        visit.setDurationMinutes(duration);
        visit.setDoctor(doctor);
        visit.setPatient(patient);
        visit.setLocation(location);
        visit.setReason(visitCommand.getReason());
        return visit;
    }
}


