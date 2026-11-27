package pl.pitula.doctorvisit.service;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pitula.doctorvisit.exceptionshandling.DoctorNotFoundException;
import pl.pitula.doctorvisit.exceptionshandling.EmailAlreadyExistException;
import pl.pitula.doctorvisit.exceptionshandling.LocationNotFoundException;
import pl.pitula.doctorvisit.model.Doctor;
import pl.pitula.doctorvisit.model.Location;
import pl.pitula.doctorvisit.model.command.CreateDoctorByAdminCommand;
import pl.pitula.doctorvisit.model.command.EditDoctorByAdminCommand;
import pl.pitula.doctorvisit.model.dto.DoctorDto;
import pl.pitula.doctorvisit.repository.DoctorRepository;
import pl.pitula.doctorvisit.repository.LocationRepository;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final DoctorRepository doctorRepository;
    private final PasswordEncoder encoder;
    private final LocationRepository locationRepository;


    @Transactional
    public DoctorDto createDoctor(CreateDoctorByAdminCommand command) {
        if (doctorRepository.existsByMail(command.getMail())) {
            throw new EmailAlreadyExistException(command.getMail());
        }
        final Doctor doctor = new Doctor();
        doctor.setFirstName(command.getFirstName());
        doctor.setLastName(command.getLastName());
        doctor.setSpecialty(command.getSpecialty());
        doctor.setMail(command.getMail());
        doctor.setPassword(encoder.encode(command.getTemporaryPassword()));
        return DoctorDto.toDto(doctorRepository.saveAndFlush(doctor));
    }

    @Transactional
    public DoctorDto assignDoctorToLocation(Long doctorId, Long locationId) {
        final Doctor doctor = doctorRepository.findById(doctorId).orElseThrow(() -> new DoctorNotFoundException(doctorId));
        final Location location = locationRepository.findById(locationId).orElseThrow(() -> new LocationNotFoundException(locationId));
        location.assignDoctor(doctor);
        return DoctorDto.toDto(doctorRepository.saveAndFlush(doctor));
    }

    @Transactional
    public DoctorDto updateDoctor(Long id, EditDoctorByAdminCommand command) {
        final Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNotFoundException(id));
        final Doctor updating = new Doctor(doctor);
        updating.setFirstName(command.getFirstName());
        updating.setLastName(command.getLastName());
        updating.setSpecialty(command.getSpecialty());
        updating.setVersion(command.getVersion());
        return DoctorDto.toDto(doctorRepository.saveAndFlush(updating));
    }

    @Transactional
    public void deactivateDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNotFoundException(id));
        doctor.setActive(false);
    }
}
