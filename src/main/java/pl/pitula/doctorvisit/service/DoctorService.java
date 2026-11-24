package pl.pitula.doctorvisit.service;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pitula.doctorvisit.exceptionshandling.DoctorEmailNotFoundException;
import pl.pitula.doctorvisit.exceptionshandling.InvalidOldPasswordException;
import pl.pitula.doctorvisit.model.Doctor;
import pl.pitula.doctorvisit.model.command.ChangePasswordCommand;
import pl.pitula.doctorvisit.model.command.EditDoctorCommand;
import pl.pitula.doctorvisit.model.dto.DoctorDto;
import pl.pitula.doctorvisit.model.dto.DoctorFilterDto;
import pl.pitula.doctorvisit.model.dto.DoctorProfileDto;
import pl.pitula.doctorvisit.repository.DoctorRepository;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final PasswordEncoder encoder;

    @Transactional(readOnly = true)
    public Page<DoctorDto> getAllDoctors(DoctorFilterDto filter, boolean onlyActive, Pageable pageable) {
        final Page<Doctor> doctors = doctorRepository.findDoctorsByCriteria(
                filter.getFirstName(),
                filter.getLastName(),
                filter.getSpecialty(),
                filter.getLocationId(),
                onlyActive,
                pageable
        );
        return doctors.map(DoctorDto::toDto);
    }

    @Transactional(readOnly = true)
    public DoctorProfileDto getLoggedDoctor(String mail) {
        Doctor doctor = doctorRepository.findByMail(mail).orElseThrow(() -> new DoctorEmailNotFoundException(mail));
        return DoctorProfileDto.toDto(doctor);
    }

    @Transactional
    public DoctorDto editLoggedDoctor(String mail, EditDoctorCommand command) {
        final Doctor doctor = doctorRepository.findByMail(mail).orElseThrow(() -> new DoctorEmailNotFoundException(mail));
        final Doctor updating = new Doctor();
        updating.setId(doctor.getId());
        updating.setFirstName(command.getFirstName());
        updating.setLastName(command.getLastName());
        updating.setSpecialty(doctor.getSpecialty());
        updating.setMail(doctor.getMail());
        updating.setPassword(doctor.getPassword());
        updating.setLocation(doctor.getLocation());
        updating.setActive(doctor.isActive());
        updating.setVersion(command.getVersion());
        return DoctorDto.toDto(doctorRepository.saveAndFlush(updating));
    }

    @Transactional
    public void changePassword(String mail, ChangePasswordCommand command) {
        final Doctor doctor = doctorRepository.findByMail(mail)
                .orElseThrow(() -> new DoctorEmailNotFoundException(mail));

        if (!encoder.matches(command.getOldPassword(), doctor.getPassword())) {
            throw new InvalidOldPasswordException();

        }
        doctor.setPassword(encoder.encode(command.getNewPassword()));
        doctorRepository.saveAndFlush(doctor);
    }
}

