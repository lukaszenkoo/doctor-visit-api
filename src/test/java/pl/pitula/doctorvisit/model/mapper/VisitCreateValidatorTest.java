package pl.pitula.doctorvisit.model.mapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.pitula.doctorvisit.configuration.VisitDurationProperties;
import pl.pitula.doctorvisit.configuration.VisitTimeSlotProperties;
import pl.pitula.doctorvisit.exceptionshandling.*;
import pl.pitula.doctorvisit.model.Location;
import pl.pitula.doctorvisit.model.Visit;
import pl.pitula.doctorvisit.model.command.VisitCommand;
import pl.pitula.doctorvisit.repository.VisitRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisitCreateValidatorTest {

    private static final Long DOCTOR_ID = 1L;
    private static final Long PATIENT_ID = 2L;
    private static final Long LOCATION_ID = 10L;

    @Mock
    private VisitRepository visitRepository;
    private VisitCreateValidator validator;
    private Location location;
    private LocalDate tomorrow;

    @BeforeEach
    void setUp() {
        VisitTimeSlotProperties hours = new VisitTimeSlotProperties();
        hours.setStartHour(8);
        hours.setStartMinutes(0);
        hours.setEndHour(18);
        hours.setEndMinutes(0);
        hours.setMinuteStep(15);

        VisitDurationProperties duration = new VisitDurationProperties();
        duration.setDuration(15);

        validator = new VisitCreateValidator(visitRepository, hours, duration);

        location = new Location();
        location.setId(LOCATION_ID);

        tomorrow = LocalDate.now().plusDays(1);
    }

    private VisitCommand command(LocalDate date, LocalTime time) {
        return new VisitCommand(DOCTOR_ID, date, time, "Checkup", LOCATION_ID);
    }

    @Test
    void shouldAcceptValidVisit() {
        VisitCommand command = command(tomorrow, LocalTime.of(10, 0));

        assertThatCode(() -> validator.validate(command, DOCTOR_ID, PATIENT_ID, location))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectVisitInThePast() {
        VisitCommand command = command(LocalDate.now().minusDays(1), LocalTime.of(10, 0));

        assertThatThrownBy(() -> validator.validate(command, DOCTOR_ID, PATIENT_ID, location))
                .isInstanceOf(VisitInPastException.class);
    }

    @Test
    void shouldRejectVisitBeforeWorkingHours() {
        VisitCommand command = command(tomorrow, LocalTime.of(7, 30));

        assertThatThrownBy(() -> validator.validate(command, DOCTOR_ID, PATIENT_ID, location))
                .isInstanceOf(VisitTimeOutOfRangeException.class);
    }

    @Test
    void shouldRejectVisitEndingAfterWorkingHours() {
        VisitCommand command = command(tomorrow, LocalTime.of(17, 50));

        assertThatThrownBy(() -> validator.validate(command, DOCTOR_ID, PATIENT_ID, location))
                .isInstanceOf(VisitTimeOutOfRangeException.class);
    }

    @Test
    void shouldRejectWhenDoctorWorksInAnotherLocation() {
        Location otherLocation = new Location();
        otherLocation.setId(99L);
        VisitCommand command = command(tomorrow, LocalTime.of(10, 0));

        assertThatThrownBy(() -> validator.validate(command, DOCTOR_ID, PATIENT_ID, otherLocation))
                .isInstanceOf(DoctorNotAvailableAtLocationException.class);
    }

    @Test
    void shouldRejectWhenDoctorHasOverlappingVisit() {
        when(visitRepository.findOverlappingVisitsForDoctor(eq(DOCTOR_ID), any(), any()))
                .thenReturn(List.of(new Visit()));
        VisitCommand command = command(tomorrow, LocalTime.of(10, 0));

        assertThatThrownBy(() -> validator.validate(command, DOCTOR_ID, PATIENT_ID, location))
                .isInstanceOf(DoctorUnavailableException.class);
    }

    @Test
    void shouldRejectWhenPatientHasOverlappingVisit() {
        when(visitRepository.findOverlappingVisitsForPatient(eq(PATIENT_ID), any(), any()))
                .thenReturn(List.of(new Visit()));
        VisitCommand command = command(tomorrow, LocalTime.of(10, 0));

        assertThatThrownBy(() -> validator.validate(command, DOCTOR_ID, PATIENT_ID, location))
                .isInstanceOf(PatientUnavailableException.class);
    }
}
