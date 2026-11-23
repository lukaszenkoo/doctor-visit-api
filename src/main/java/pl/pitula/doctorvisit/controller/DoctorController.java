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
import pl.pitula.doctorvisit.model.command.EditDoctorCommand;
import pl.pitula.doctorvisit.model.dto.*;
import pl.pitula.doctorvisit.model.dto.*;
import pl.pitula.doctorvisit.service.DoctorService;
import pl.pitula.doctorvisit.service.VisitService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/doctors")
public class DoctorController {

    private final VisitService visitService;
    private final DoctorService doctorService;

    @GetMapping("/{doctorId}/available-slots")
    public ResponseEntity<List<LocalTime>> getAvailableSlots(@PathVariable Long doctorId, @RequestParam LocalDate date) {
        return ResponseEntity.ok(visitService.getAvailableSlots(doctorId, date));
    }

    @GetMapping
    public ResponseEntity<Page<DoctorDto>> getAllDoctors(@Valid @ModelAttribute DoctorFilterDto filter, @PageableDefault Pageable pageable) {
        return ResponseEntity.ok(doctorService.getAllDoctors(filter, true,  pageable));
    }

    @GetMapping("/me")
    public ResponseEntity<DoctorProfileDto> getLoggedDoctor(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(doctorService.getLoggedDoctor(jwt.getSubject()));
    }

    @GetMapping("/me/visits")
    public ResponseEntity<Page<DoctorVisitDto>> getDoctorVisitsList(@AuthenticationPrincipal Jwt jwt, @Valid @ModelAttribute VisitFilterDto filter, @PageableDefault Pageable pageable) {
        return ResponseEntity.ok(visitService.getLoggedDoctorVisits(jwt.getSubject(), filter, pageable));
    }

    @PutMapping("/me")
    public ResponseEntity<DoctorDto> updateDoctor(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody EditDoctorCommand command) {
        return ResponseEntity.ok(doctorService.editLoggedDoctor(jwt.getSubject(), command));
    }

    @PutMapping("/me/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ChangePasswordCommand command) {
        doctorService.changePassword(jwt.getSubject(), command);
        return ResponseEntity.noContent().build();

    }
}
