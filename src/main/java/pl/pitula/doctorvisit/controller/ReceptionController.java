package pl.pitula.doctorvisit.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.pitula.doctorvisit.model.command.CreatePatientByReceptionCommand;
import pl.pitula.doctorvisit.model.command.VisitCommand;
import pl.pitula.doctorvisit.model.dto.PatientDto;
import pl.pitula.doctorvisit.model.dto.PatientFilterDto;
import pl.pitula.doctorvisit.model.dto.VisitDto;
import pl.pitula.doctorvisit.service.ReceptionService;

@RestController
@RequestMapping("/api/v1/receptions")
@RequiredArgsConstructor
public class ReceptionController {

    private final ReceptionService receptionService;

    @GetMapping("/patients")
    public ResponseEntity<Page<PatientDto>> getPatients(@Valid @ModelAttribute PatientFilterDto filter, @PageableDefault Pageable pageable) {
        return ResponseEntity.ok(receptionService.getPatients(filter, pageable));
    }

    @PostMapping("/patients")
    public ResponseEntity<PatientDto> createPatient(@Valid @RequestBody CreatePatientByReceptionCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(receptionService.createPatient(command));
    }

    @PostMapping("/patients/{patientId}/visits")
    public ResponseEntity<VisitDto> createVisitForPatient(@PathVariable Long patientId, @Valid @RequestBody VisitCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(receptionService.createVisitForPatient(patientId, command));
    }
}


