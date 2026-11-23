package pl.pitula.doctorvisit.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pitula.doctorvisit.exceptionshandling.EmailAlreadyExistException;
import pl.pitula.doctorvisit.model.Patient;
import pl.pitula.doctorvisit.model.command.LoginCommand;
import pl.pitula.doctorvisit.model.command.PatientRegisterCommand;
import pl.pitula.doctorvisit.model.dto.PatientDto;
import pl.pitula.doctorvisit.repository.PatientRepository;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final PatientRepository patientRepository;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public PatientDto register(PatientRegisterCommand command) {

        patientRepository.findByMail(command.getMail()).ifPresent(patient -> {
            throw new EmailAlreadyExistException(command.getMail());
        });

        final Patient patient = new Patient(
                command.getFirstName(),
                command.getLastName(),
                command.getBirthDate(),
                command.getMail(),
                encoder.encode(command.getPassword()),
                command.getPhoneNumber(),
                command.getInsuranceCompany(),
                command.getInsuranceNumber()
        );
        Patient savedPatient = patientRepository.save(patient);
        return PatientDto.toDto(savedPatient);
    }

    public String login(LoginCommand command) {


        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(
                        command.getMail(),
                        command.getPassword()
                );

        Authentication authentication = authenticationManager.authenticate(authenticationToken);


        String role = authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority()
                .replace("ROLE_", "");

        return jwtService.generateToken(command.getMail(), role);
    }
}

