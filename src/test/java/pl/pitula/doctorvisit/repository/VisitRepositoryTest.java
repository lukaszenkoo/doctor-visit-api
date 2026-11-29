package pl.pitula.doctorvisit.repository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import pl.pitula.doctorvisit.model.Doctor;
import pl.pitula.doctorvisit.model.Location;
import pl.pitula.doctorvisit.model.Patient;
import pl.pitula.doctorvisit.model.Visit;
import pl.pitula.doctorvisit.model.dto.DoctorVisitDto;
import pl.pitula.doctorvisit.model.dto.VisitDto;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DataJpaTest
class VisitRepositoryTest {

    private static final LocalDate DAY = LocalDate.of(2030, 1, 10);
    private static final LocalDate NEXT_DAY = DAY.plusDays(1);
    private static final Pageable FIRST_PAGE = PageRequest.of(0, 10);

    @Autowired private VisitRepository visitRepository;
    @Autowired private DoctorRepository doctorRepository;
    @Autowired private PatientRepository patientRepository;
    @Autowired private LocationRepository locationRepository;

    private Doctor doctor;
    private Patient patient;
    private Patient otherPatient;
    private Visit patientMorningVisit;

    @BeforeEach
    void setUp() {
        Location location = new Location();
        location.setName("Test Clinic");
        location.setCity("Test City");
        location = locationRepository.save(location);

        doctor = new Doctor();
        doctor.setFirstName("Gregory");
        doctor.setLastName("House");
        doctor.setSpecialty(Doctor.Specialty.GENERAL_MEDICINE);
        doctor.setMail("house@test.pl");
        doctor.setPassword("secret");
        doctor.setLocation(location);
        doctor = doctorRepository.save(doctor);

        patient = patientRepository.save(new Patient("Anna", "Nowak", LocalDate.of(1990, 1, 1),
                "anna@test.pl", "secret", "123456789", "Insurer", "111"));
        otherPatient = patientRepository.save(new Patient("Jan", "Kowalski", LocalDate.of(1985, 5, 5),
                "jan@test.pl", "secret", "987654321", "Insurer", "222"));

        patientMorningVisit = saveVisit(patient, DAY.atTime(10, 0), "Checkup", location);
        saveVisit(patient, NEXT_DAY.atTime(11, 0), "Headache", location);
        saveVisit(otherPatient, DAY.atTime(12, 0), "Back pain", location);
    }

    private Visit saveVisit(Patient visitPatient, LocalDateTime start, String reason, Location location) {
        Visit visit = new Visit();
        visit.setDoctor(doctor);
        visit.setPatient(visitPatient);
        visit.setLocation(location);
        visit.setStartDate(start);
        visit.setEndDate(start.plusMinutes(15));
        visit.setDurationMinutes(15);
        visit.setReason(reason);
        return visitRepository.save(visit);
    }

    @Test
    @DisplayName("all visits: filters by doctor name and patient name")
    void allVisitsFilteredByDoctorAndPatientName() {
        List<VisitDto> result = visitRepository.findVisitsByCriteria(
                "house", "kowal", null, null, null, FIRST_PAGE).getContent();

        assertThat(result).extracting(VisitDto::reason).containsExactly("Back pain");
    }

    @Test
    @DisplayName("patient visits: returns only visits of the logged patient")
    void patientVisitsReturnOnlyOwnVisits() {
        List<VisitDto> result = visitRepository.findPatientVisitsByCriteria(
                "anna@test.pl", null, null, null, null, FIRST_PAGE).getContent();

        assertThat(result)
                .extracting(VisitDto::reason)
                .containsExactlyInAnyOrder("Checkup", "Headache");
    }

    @Test
    @DisplayName("patient visits: DTO contains doctor full name and separate date and time")
    void patientVisitsMapToDto() {
        VisitDto visit = visitRepository.findPatientVisitsByCriteria(
                "anna@test.pl", null, "checkup", null, null, FIRST_PAGE).getContent().get(0);

        assertThat(visit.doctorName()).isEqualTo("Gregory House");
        assertThat(visit.visitDate()).isEqualTo(DAY);
        assertThat(visit.visitTime()).isEqualTo(LocalTime.of(10, 0));
        assertThat(visit.reason()).isEqualTo("Checkup");
    }

    @Test
    @DisplayName("patient visits: filters by date range")
    void patientVisitsFilteredByDateRange() {
        List<VisitDto> result = visitRepository.findPatientVisitsByCriteria(
                "anna@test.pl", null, null,
                NEXT_DAY.atStartOfDay(), NEXT_DAY.atTime(23, 59, 59),
                FIRST_PAGE).getContent();

        assertThat(result).extracting(VisitDto::reason).containsExactly("Headache");
    }

    @Test
    @DisplayName("doctor visits: DTO contains patient full name, filter by patient name works")
    void doctorVisitsFilteredByPatientName() {
        List<DoctorVisitDto> result = visitRepository.findDoctorVisitsByCriteria(
                "house@test.pl", "kowal", null, null, null, FIRST_PAGE).getContent();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).patientName()).isEqualTo("Jan Kowalski");
    }

    @Test
    @DisplayName("doctor visits: DTO contains patient full name and separate date and time")
    void doctorVisitsMapToDto() {
        List<DoctorVisitDto> visits = visitRepository.findDoctorVisitsByCriteria(
                "house@test.pl", null, "checkup", null, null, FIRST_PAGE).getContent();

        assertThat(visits).hasSize(1);
        DoctorVisitDto visit = visits.get(0);

        assertThat(visit.patientName()).isEqualTo("Anna Nowak");
        assertThat(visit.visitDate()).isEqualTo(DAY);
        assertThat(visit.visitTime()).isEqualTo(LocalTime.of(10, 0));
        assertThat(visit.reason()).isEqualTo("Checkup");
    }

    @Test
    @DisplayName("visit by id and mail: found for owner, not found for another patient")
    void visitByIdAndMailOnlyForOwner() {
        Long visitId = patientMorningVisit.getId();

        assertThat(visitRepository.findPatientVisitByIdAndMail(visitId, "anna@test.pl")).isPresent();
        assertThat(visitRepository.findPatientVisitByIdAndMail(visitId, "jan@test.pl")).isEmpty();
    }

    @Test
    @DisplayName("overlap: doctor visit overlapping in time is found")
    void doctorOverlapFound() {
        List<Visit> result = visitRepository.findOverlappingVisitsForDoctor(
                doctor.getId(), DAY.atTime(10, 5), DAY.atTime(10, 20));

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("overlap: visit starting exactly when previous ends is not a conflict")
    void doctorAdjacentVisitIsNotOverlap() {
        List<Visit> result = visitRepository.findOverlappingVisitsForDoctor(
                doctor.getId(), DAY.atTime(10, 15), DAY.atTime(10, 30));

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("overlap: patient visit overlapping in time is found only for that patient")
    void patientOverlapOnlyForThatPatient() {
        LocalDateTime start = DAY.atTime(10, 0);
        LocalDateTime end = DAY.atTime(10, 15);

        assertThat(visitRepository.findOverlappingVisitsForPatient(patient.getId(), start, end)).hasSize(1);
        assertThat(visitRepository.findOverlappingVisitsForPatient(otherPatient.getId(), start, end)).isEmpty();
    }

    @Test
    @DisplayName("day visits: returns doctor visits of a given day sorted by start time")
    void doctorVisitsForDaySorted() {
        List<Visit> result = visitRepository.findDoctorVisitsForDay(
                doctor.getId(), DAY.atStartOfDay(), NEXT_DAY.atStartOfDay());

        assertThat(result).extracting(Visit::getReason).containsExactly("Checkup", "Back pain");
    }
}