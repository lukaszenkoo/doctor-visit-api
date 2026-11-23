package pl.pitula.doctorvisit.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.pitula.doctorvisit.model.command.LoginCommand;
import pl.pitula.doctorvisit.model.command.PatientRegisterCommand;
import pl.pitula.doctorvisit.model.dto.LoginResponseDto;
import pl.pitula.doctorvisit.model.dto.PatientDto;
import pl.pitula.doctorvisit.service.AuthService;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    public ResponseEntity<PatientDto> registerNewPatient(@Valid @RequestBody PatientRegisterCommand command) {
        return new ResponseEntity<>(service.register(command), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginCommand command) {
        String token = service.login(command);
        return new ResponseEntity<>(new LoginResponseDto(token), HttpStatus.CREATED);
    }
}
