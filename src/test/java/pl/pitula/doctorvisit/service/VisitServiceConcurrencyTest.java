package pl.pitula.doctorvisit.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pl.pitula.doctorvisit.exceptionshandling.DoctorUnavailableException;
import pl.pitula.doctorvisit.exceptionshandling.PatientUnavailableException;
import pl.pitula.doctorvisit.model.Doctor;
import pl.pitula.doctorvisit.model.Location;
import pl.pitula.doctorvisit.model.Patient;
import pl.pitula.doctorvisit.model.Visit;
import pl.pitula.doctorvisit.model.command.VisitCommand;
import pl.pitula.doctorvisit.model.dto.VisitDto;
import pl.pitula.doctorvisit.repository.DoctorRepository;
import pl.pitula.doctorvisit.repository.LocationRepository;
import pl.pitula.doctorvisit.repository.PatientRepository;
import pl.pitula.doctorvisit.repository.VisitRepository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

// Deliberately not @Transactional: each booking must run
// in its own transaction, like real concurrent requests.
@ActiveProfiles("test")
@SpringBootTest
class VisitServiceConcurrencyTest {

    private static final int THREADS = 10;
    private static final int TIMEOUT_SECONDS = 15;
    private static final LocalTime VISIT_TIME = LocalTime.of(10, 0);

    @Autowired
    private VisitService visitService;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private VisitRepository visitRepository;

    private final LocalDate visitDate = LocalDate.now().plusDays(1);
    private final List<Doctor> doctors = new ArrayList<>();
    private final List<Patient> patients = new ArrayList<>();

    private Location location;

    @BeforeEach
    void setUp() {
        location = new Location();
        location.setName("Test Clinic");
        location = locationRepository.saveAndFlush(location);

        for (int i = 0; i < THREADS; i++) {
            Doctor doctor = new Doctor(
                    "Gregory",
                    "House",
                    Doctor.Specialty.GENERAL_MEDICINE
            );

            doctor.setMail("doctor" + i + ".concurrency@test.com");
            location.assignDoctor(doctor);
            doctors.add(doctorRepository.saveAndFlush(doctor));

            Patient patient = new Patient();
            patient.setFirstName("John");
            patient.setLastName("Smith");
            patient.setMail("patient" + i + ".concurrency@test.com");
            patients.add(patientRepository.saveAndFlush(patient));
        }
    }

    // Removes only test data, preserving Liquibase seed data.
    @AfterEach
    void tearDown() {
        doctors.forEach(doctor ->
                visitRepository.deleteAll(visitsOfDoctorInTestSlot(doctor)));

        patientRepository.deleteAll(patients);

        doctorRepository.deleteAllById(
                doctors.stream()
                        .map(Doctor::getId)
                        .toList()
        );

        if (location != null) {
            locationRepository.deleteById(location.getId());
        }
    }

    // Same doctor, different patients: only the doctor lock protects the slot
    @Test
    @DisplayName("many patients book the same doctor at the same time: only one visit is saved")
    void doctorCannotBeDoubleBooked() throws Exception {
        // given
        Doctor sharedDoctor = doctors.get(0);

        // when
        BookingResults results = runConcurrently(patients.stream()
                .map(patient -> booking(sharedDoctor, patient))
                .toList());

        // then
        assertThat(results.successes()).isEqualTo(1);

        assertThat(results.failures())
                .hasSize(THREADS - 1)
                .allSatisfy(e -> assertThat(e)
                        .isInstanceOf(DoctorUnavailableException.class));

        assertThat(visitsOfDoctorInTestSlot(sharedDoctor)).hasSize(1);
    }

    // Same patient, different doctors: only the patient lock protects the slot
    @Test
    @DisplayName("one patient books many doctors at the same time: only one visit is saved")
    void patientCannotBeDoubleBooked() throws Exception {
        // given
        Patient sharedPatient = patients.get(0);

        // when
        BookingResults results = runConcurrently(doctors.stream()
                .map(doctor -> booking(doctor, sharedPatient))
                .toList());

        // then
        assertThat(results.successes()).isEqualTo(1);

        assertThat(results.failures())
                .hasSize(THREADS - 1)
                .allSatisfy(e -> assertThat(e)
                        .isInstanceOf(PatientUnavailableException.class));

        assertThat(visitsOfPatientInTestSlot(sharedPatient)).hasSize(1);
    }

    private record BookingResults(int successes, List<Throwable> failures) {
    }

    private BookingResults runConcurrently(List<Callable<VisitDto>> bookings) throws Exception {

        // The pool must be large enough for all tasks to reach the start gate.
        ExecutorService executor = Executors.newFixedThreadPool(bookings.size());

        CountDownLatch readyGate = new CountDownLatch(bookings.size());
        CountDownLatch startGate = new CountDownLatch(1);

        List<Future<VisitDto>> futures = new ArrayList<>();
        List<Throwable> failures = new ArrayList<>();

        int successes = 0;

        try {
            for (Callable<VisitDto> booking : bookings) {
                futures.add(executor.submit(() -> {
                    readyGate.countDown();
                    startGate.await();
                    return booking.call();
                }));
            }

            // Release booking tasks only after all workers are ready.
            assertThat(readyGate.await(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                    .as("all threads should be ready")
                    .isTrue();

            startGate.countDown();

            for (Future<VisitDto> future : futures) {
                try {
                    future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
                    successes++;
                } catch (ExecutionException e) {
                    failures.add(e.getCause());
                }
            }

        } finally {
            // Stop worker threads before cleaning up test data.
            executor.shutdownNow();

            assertThat(executor.awaitTermination(TIMEOUT_SECONDS, TimeUnit.SECONDS))
                    .as("all threads should terminate")
                    .isTrue();
        }

        return new BookingResults(successes, failures);
    }

    private Callable<VisitDto> booking(Doctor doctor, Patient patient) {
        VisitCommand command = new VisitCommand(
                doctor.getId(),
                visitDate,
                VISIT_TIME,
                "Checkup",
                location.getId()
        );

        return () -> visitService.createVisitForLoggedPatient(
                command,
                patient.getMail()
        );
    }

    private List<Visit> visitsOfDoctorInTestSlot(Doctor doctor) {
        LocalDateTime start = visitDate.atTime(VISIT_TIME);

        return visitRepository.findOverlappingVisitsForDoctor(
                doctor.getId(),
                start,
                start.plusMinutes(1)
        );
    }

    private List<Visit> visitsOfPatientInTestSlot(Patient patient) {
        LocalDateTime start = visitDate.atTime(VISIT_TIME);

        return visitRepository.findOverlappingVisitsForPatient(
                patient.getId(),
                start,
                start.plusMinutes(1)
        );
    }
}