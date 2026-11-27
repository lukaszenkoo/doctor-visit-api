package pl.pitula.doctorvisit.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pitula.doctorvisit.exceptionshandling.InvalidOldPasswordException;
import pl.pitula.doctorvisit.exceptionshandling.PatientEmailNotFoundException;
import pl.pitula.doctorvisit.model.Patient;
import pl.pitula.doctorvisit.model.command.ChangePasswordCommand;
import pl.pitula.doctorvisit.model.command.CreatePatientByReceptionCommand;
import pl.pitula.doctorvisit.model.command.EditPatientCommand;
import pl.pitula.doctorvisit.model.command.UnloggedPatientVisitCommand;
import pl.pitula.doctorvisit.model.dto.PatientDto;
import pl.pitula.doctorvisit.model.dto.PatientFilterDto;
import pl.pitula.doctorvisit.model.dto.PatientProfileDto;
import pl.pitula.doctorvisit.repository.PatientRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PatientService {

    public final PatientRepository patientRepository;
    private final PasswordEncoder encoder;


    @Transactional(readOnly = true)
    public PatientProfileDto getLoggedPatient(String mail) {
        final Patient patient = patientRepository.findByMail(mail)
                .orElseThrow(() -> new PatientEmailNotFoundException(mail));
        return PatientProfileDto.toDto(patient);
    }

    @Transactional(readOnly = true)
    public Page<PatientDto> searchPatients(PatientFilterDto filter, Pageable pageable) {
        Page<Patient> patientsByCriteria = patientRepository.findPatientsByCriteria(
                filter.getFirstName(),
                filter.getLastName(),
                filter.getMail(),
                filter.getInsuranceCompany(),
                pageable
        );
        return patientsByCriteria.map(PatientDto::toDto);
    }

    @Transactional
    public Patient findOrCreateUnloggedPatient(UnloggedPatientVisitCommand command) {

        if (command.getMail() != null && !command.getMail().isBlank()) {
            Optional<Patient> patientByEmail = patientRepository.lockPatientByMail(command.getMail());

            if (patientByEmail.isPresent()) {
                return patientByEmail.get();
            }
        }

        return patientRepository.lockPatientByPersonalData(
                        command.getFirstName(),
                        command.getLastName(),
                        command.getBirthDate(),
                        command.getInsuranceNumber()
                )
                .orElseGet(() -> {
                    Patient patient = new Patient(
                            command.getFirstName(),
                            command.getLastName(),
                            command.getBirthDate(),
                            command.getMail(),
                            command.getPhoneNumber(),
                            command.getInsuranceCompany(),
                            command.getInsuranceNumber()
                    );

                    return patientRepository.save(patient);
                });
    }

    @Transactional
    public PatientDto createPatientByReception(CreatePatientByReceptionCommand command) {

        Patient patient = patientRepository
                .findByFirstNameAndLastNameAndBirthDateAndInsuranceNumber(
                        command.getFirstName(),
                        command.getLastName(),
                        command.getBirthDate(),
                        command.getInsuranceNumber()
                )
                .orElseGet(() -> createNewPatient(command));

        return PatientDto.toDto(patient);
    }

    private Patient createNewPatient(CreatePatientByReceptionCommand command) {
        String mail = blankToNull(command.getMail());


        if (mail != null && patientRepository.existsByMail(mail)) {
            throw new EmailAlreadyExistException(mail);

        }

        return patientRepository.save(
                new Patient(
                        command.getFirstName(),
                        command.getLastName(),
                        command.getBirthDate(),
                        mail,
                        command.getPhoneNumber(),
                        command.getInsuranceCompany(),
                        command.getInsuranceNumber()
                )
        );
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    @Transactional
    public PatientDto editLoggedPatient(String mail, EditPatientCommand command) {
        final Patient patient = patientRepository.findByMail(mail)
                .orElseThrow(() -> new PatientEmailNotFoundException(mail));

        final Patient updating = new Patient(patient);
        updating.setFirstName(command.getFirstName());
        updating.setLastName(command.getLastName());
        updating.setBirthDate(command.getBirthDate());
        updating.setPhoneNumber(command.getPhoneNumber());
        updating.setInsuranceCompany(command.getInsuranceCompany());
        updating.setInsuranceNumber(command.getInsuranceNumber());
        updating.setVersion(command.getVersion());
        return PatientDto.toDto(patientRepository.saveAndFlush(updating));
    }

    @Transactional
    public void changePassword(String mail, ChangePasswordCommand command) {
        final Patient patient = patientRepository.findByMail(mail)
                .orElseThrow(() -> new PatientEmailNotFoundException(mail));

        if (!encoder.matches(command.getOldPassword(), patient.getPassword())) {
            throw new InvalidOldPasswordException();

        }
        patient.setPassword(encoder.encode(command.getNewPassword()));
        patientRepository.saveAndFlush(patient);
    }
}
