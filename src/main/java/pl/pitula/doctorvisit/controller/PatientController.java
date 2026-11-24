package pl.pitula.doctorvisit.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pl.pitula.doctorvisit.model.command.ChangePasswordCommand;
import pl.pitula.doctorvisit.model.command.EditPatientCommand;
import pl.pitula.doctorvisit.model.dto.PatientDto;
import pl.pitula.doctorvisit.model.dto.PatientProfileDto;
import pl.pitula.doctorvisit.model.dto.VisitDto;
import pl.pitula.doctorvisit.model.dto.VisitFilterDto;
import pl.pitula.doctorvisit.service.PatientService;
import pl.pitula.doctorvisit.service.VisitService;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final VisitService visitService;

    @GetMapping("/me")
    public ResponseEntity<PatientProfileDto> getLoggedPatient(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(patientService.getLoggedPatient(jwt.getSubject()));
    }

    @GetMapping("/me/visits")
    public ResponseEntity<Page<VisitDto>> getLoggedPatientVisits(@AuthenticationPrincipal Jwt jwt, @Valid @ModelAttribute VisitFilterDto filter, @PageableDefault Pageable pageable) {
        return ResponseEntity.ok(visitService.getLoggedPatientVisits(jwt.getSubject(), filter, pageable));
    }

    @PutMapping("/me")
    public ResponseEntity<PatientDto> updatePatient(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody EditPatientCommand command) {
        return ResponseEntity.ok(patientService.editLoggedPatient(jwt.getSubject(), command));
    }

    @DeleteMapping("/me/visits/{id}")
    public ResponseEntity<Void> deletePatientVisit(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        visitService.deletePatientVisit(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ChangePasswordCommand command) {
        patientService.changePassword(jwt.getSubject(), command);
        return ResponseEntity.noContent().build();
    }
}
