package pl.pitula.doctorvisit.controller;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pl.pitula.doctorvisit.model.command.UnloggedPatientVisitCommand;
import pl.pitula.doctorvisit.model.command.VisitCommand;
import pl.pitula.doctorvisit.model.dto.VisitDto;
import pl.pitula.doctorvisit.model.dto.VisitFilterDto;
import pl.pitula.doctorvisit.service.VisitService;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/visits")
public class VisitController {

    private final VisitService visitService;

    @PostMapping
    public ResponseEntity<VisitDto> createVisit(@Valid @RequestBody VisitCommand command, @AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getSubject();
        return new ResponseEntity<>(visitService.createVisitForLoggedPatient(command, email), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<VisitDto>> getAllVisits(@Valid @ModelAttribute VisitFilterDto filter, @PageableDefault Pageable pageable) {
        return ResponseEntity.ok(visitService.getAllVisits(filter, pageable));
    }

    @PostMapping("/unlogged")
    public ResponseEntity<VisitDto> createVisitForUnloggedPatient(@Valid @RequestBody UnloggedPatientVisitCommand command) {
        return new ResponseEntity<>(visitService.createVisitForUnloggedPatient(command), HttpStatus.CREATED);
    }
}
