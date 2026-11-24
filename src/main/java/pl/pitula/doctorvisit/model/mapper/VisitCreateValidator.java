package pl.pitula.doctorvisit.model.mapper;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Component;
import pl.pitula.doctorvisit.configuration.VisitDurationProperties;
import pl.pitula.doctorvisit.configuration.VisitTimeSlotProperties;
import pl.pitula.doctorvisit.exceptionshandling.*;
import pl.pitula.doctorvisit.model.Location;
import pl.pitula.doctorvisit.model.Visit;
import pl.pitula.doctorvisit.model.command.VisitCommand;
import pl.pitula.doctorvisit.repository.VisitRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
@AllArgsConstructor
@Getter
@Setter
public class VisitCreateValidator {

    private final VisitRepository visitRepository;
    private final VisitTimeSlotProperties visitTimeSlotProperties;
    private final VisitDurationProperties durationProperties;

    public void validate(VisitCommand command, Long doctorId, Long patientId, Location location) {

        final int duration = durationProperties.getDuration();

        validateDoctorLocation(command.getLocationId(), location);

        LocalDateTime startDate = command.getDate().atTime(command.getVisitTime());
        LocalDateTime endDate = startDate.plusMinutes(duration);

        validateVisitInPast(startDate);

        LocalTime startLimit = LocalTime.of(visitTimeSlotProperties.getStartHour(), visitTimeSlotProperties.getStartMinutes());
        LocalTime endLimit = LocalTime.of(visitTimeSlotProperties.getEndHour(), visitTimeSlotProperties.getEndMinutes());

        validateStartTimeWithinLimits(startDate.toLocalTime(),
                startLimit,
                endLimit);

        validateEndTimeWithinLimits(endDate.toLocalTime(),
                startLimit,
                endLimit);

        validateDoctorAvailability(doctorId, startDate, endDate);
        validatePatientAvailability(patientId, startDate, endDate);


    }

    private void validateDoctorLocation(Long locationId, Location doctorLocation) {

        if (doctorLocation == null || !doctorLocation.getId().equals(locationId)) {
            throw new DoctorNotAvailableAtLocationException(locationId);
        }
    }

    private void validateEndTimeWithinLimits(LocalTime endVisitTime, LocalTime startLimit, LocalTime endLimit) {
        if (endVisitTime.isAfter(endLimit)) {
            throw new VisitTimeOutOfRangeException(
                    null, endVisitTime, null, endLimit,
                    "Visit cannot end after working hours: " + endLimit
            );
        }
        if (endVisitTime.isBefore(startLimit)) {
            throw new VisitTimeOutOfRangeException(
                    null, endVisitTime, startLimit, null,
                    "Visit cannot end before working hours: " + startLimit
            );
        }
    }

    private void validateStartTimeWithinLimits(LocalTime visitStartTime, LocalTime startLimit, LocalTime endLimit) {
        if (visitStartTime.isBefore(startLimit)) {
            throw new VisitTimeOutOfRangeException(
                    visitStartTime, null, startLimit, null,
                    "Visit cannot start before working hours: " + startLimit
            );
        }
        if (visitStartTime.isAfter(endLimit)) {
            throw new VisitTimeOutOfRangeException(
                    visitStartTime, null, null, endLimit,
                    "Visit cannot start after working hours: " + endLimit
            );
        }
    }

    private void validateDoctorAvailability(Long doctorId, LocalDateTime startDate, LocalDateTime endDate) {
        final List<Visit> overlappingVisitsForDoctor = visitRepository.findOverlappingVisitsForDoctor(doctorId, startDate, endDate);
        if (!overlappingVisitsForDoctor.isEmpty()) {
            throw new DoctorUnavailableException(doctorId);
        }
    }

    private void validatePatientAvailability(Long patientId, LocalDateTime startDate, LocalDateTime endDate) {
        final List<Visit> overlappingVisitsForPatient = visitRepository.findOverlappingVisitsForPatient(patientId, startDate, endDate);
        if (!overlappingVisitsForPatient.isEmpty()) {
            throw new PatientUnavailableException(patientId);
        }
    }

    private void validateVisitInPast(LocalDateTime startDate) {
        if (startDate.isBefore(LocalDateTime.now())) {
            throw new VisitInPastException(startDate);

        }
    }
}




