package pl.pitula.doctorvisit.service;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pitula.doctorvisit.configuration.VisitDurationProperties;
import pl.pitula.doctorvisit.configuration.VisitTimeSlotProperties;
import pl.pitula.doctorvisit.exceptionshandling.*;
import pl.pitula.doctorvisit.exceptionshandling.*;
import pl.pitula.doctorvisit.model.Doctor;
import pl.pitula.doctorvisit.model.Location;
import pl.pitula.doctorvisit.model.Patient;
import pl.pitula.doctorvisit.model.Visit;
import pl.pitula.doctorvisit.model.command.UnloggedPatientVisitCommand;
import pl.pitula.doctorvisit.model.command.VisitCommand;
import pl.pitula.doctorvisit.model.dto.DoctorVisitDto;
import pl.pitula.doctorvisit.model.dto.VisitDto;
import pl.pitula.doctorvisit.model.dto.VisitFilterDto;
import pl.pitula.doctorvisit.model.mapper.VisitCommandToVisitMapper;
import pl.pitula.doctorvisit.model.mapper.VisitCreateValidator;
import pl.pitula.doctorvisit.model.mapper.VisitFilterHelper;

import pl.pitula.doctorvisit.repository.DoctorRepository;
import pl.pitula.doctorvisit.repository.PatientRepository;
import pl.pitula.doctorvisit.repository.VisitRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class VisitService {
    private final VisitRepository visitRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final VisitCommandToVisitMapper visitCommandToVisitMapper;
    private final VisitCreateValidator visitCreateValidator;
    private final VisitFilterHelper filterHelper;
    private final PatientService patientService;
    private final VisitTimeSlotProperties visitTimeSlotProperties;
    private final VisitDurationProperties visitDurationProperties;


    @Transactional
    public VisitDto createVisitForLoggedPatient(VisitCommand command, String email) {

        Doctor doctor = findDoctorOrThrow(command.getDoctorId());
        Patient patient = findPatientOrThrow(email);
        Location location = doctor.getLocation();
        return createVisitForPatient(command, patient, doctor, location);
    }

    @Transactional
    public VisitDto createVisitForUnloggedPatient(UnloggedPatientVisitCommand command) {
        Doctor doctor = findDoctorOrThrow(command.getDoctorId());
        Patient patient = patientService.findOrCreateUnloggedPatient(command);
        Location location = doctor.getLocation();
        return createVisitForPatient(command.toVisitCommand(), patient, doctor, location);
    }

    @Transactional
    public VisitDto createVisitForExistingPatient(Long patientId, VisitCommand command) {

        Doctor doctor = findDoctorOrThrow(command.getDoctorId());
        Patient patient = findPatientOrThrow(patientId);
        Location location = doctor.getLocation();
        return createVisitForPatient(command, patient, doctor, location);
    }

    private VisitDto createVisitForPatient(VisitCommand command, Patient patient, Doctor doctor, Location location) {

        visitCreateValidator.validate(command, doctor.getId(), patient.getId(), location);

        Visit newVisit = visitCommandToVisitMapper.visitCommandToVisit(command, doctor, patient, location);
        Visit saved = visitRepository.saveAndFlush(newVisit);
        return VisitDto.toDto(saved);
    }

    private Doctor findDoctorOrThrow(Long doctorId) {
        final Doctor doctor = doctorRepository.lockDoctorById(doctorId).orElseThrow(() -> new DoctorNotFoundException(doctorId));
        if (!doctor.isActive()) {
            throw new DoctorInactiveException(doctorId);
        }
        return doctor;
    }

    private Patient findPatientOrThrow(String mail) {
        return patientRepository.lockPatientByMail(mail).orElseThrow(() -> new PatientEmailNotFoundException(mail));
    }

    private Patient findPatientOrThrow(Long patientId) {
        return patientRepository.lockPatientById(patientId).orElseThrow(() -> new PatientNotFoundException(patientId));
    }

    public Page<VisitDto> getAllVisits(VisitFilterDto filter, Pageable pageable) {

        filterHelper.validate(filter);

        Page<Visit> visits = visitRepository.findVisitsByCriteria(
                filterHelper.blankToNull(filter.getDoctorName()),
                filterHelper.blankToNull(filter.getPatientName()),
                filterHelper.blankToNull(filter.getReason()),
                filterHelper.getDateFrom(filter),
                filterHelper.getDateTo(filter),
                pageable
        );
        return visits.map(VisitDto::toDto);
    }

    @Transactional(readOnly = true)
    public Page<VisitDto> getLoggedPatientVisits(String mail, VisitFilterDto filter, Pageable pageable) {
        filterHelper.validate(filter);

        Page<Visit> visits = visitRepository.findPatientVisitsByCriteria(
                mail,
                filterHelper.blankToNull(filter.getDoctorName()),
                filterHelper.blankToNull(filter.getReason()),
                filterHelper.getDateFrom(filter),
                filterHelper.getDateTo(filter),
                pageable
        );
        return visits.map(VisitDto::toDto);
    }

    @Transactional(readOnly = true)
    public Page<DoctorVisitDto> getLoggedDoctorVisits(String mail, VisitFilterDto filter, Pageable pageable) {

        filterHelper.validate(filter);

        Page<Visit> visits = visitRepository.findDoctorVisitsByCriteria(
                mail,
                filterHelper.blankToNull(filter.getPatientName()),
                filterHelper.blankToNull(filter.getReason()),
                filterHelper.getDateFrom(filter),
                filterHelper.getDateTo(filter),
                pageable
        );
        return visits.map(DoctorVisitDto::toDto);
    }

    @Transactional
    public void deletePatientVisit(Long id, String mail) {
        visitRepository.delete(visitRepository.findPatientVisitByIdAndMail(id, mail)
                .orElseThrow(() -> new VisitNotFoundException(id)));
    }

    @Transactional(readOnly = true)
    public List<LocalTime> getAvailableSlots(Long doctorId, LocalDate date) {

        doctorRepository.findById(doctorId).orElseThrow(() -> new DoctorNotFoundException(doctorId));

        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

        List<Visit> visits = visitRepository.findDoctorVisitsForDay(
                doctorId,
                dayStart,
                dayEnd
        );

        List<LocalTime> availableSlots = new ArrayList<>();

        LocalTime current = LocalTime.of(
                visitTimeSlotProperties.getStartHour(),
                visitTimeSlotProperties.getStartMinutes()
        );

        LocalTime end = LocalTime.of(
                visitTimeSlotProperties.getEndHour(),
                visitTimeSlotProperties.getEndMinutes()
        );

        int step = visitTimeSlotProperties.getMinuteStep();
        int duration = visitDurationProperties.getDuration();

        while (!current.plusMinutes(duration).isAfter(end)) {

            LocalDateTime slotStart = date.atTime(current);
            LocalDateTime slotEnd = slotStart.plusMinutes(duration);

            boolean occupied = visits.stream()
                    .anyMatch(visit ->
                            visit.getStartDate().isBefore(slotEnd)
                                    && visit.getEndDate().isAfter(slotStart)
                    );

            if (!occupied) {
                availableSlots.add(current);
            }
            current = current.plusMinutes(step);
        }
        return availableSlots;
    }
}

