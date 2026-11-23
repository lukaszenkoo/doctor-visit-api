package pl.pitula.doctorvisit.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.pitula.doctorvisit.model.command.CreateDoctorByAdminCommand;
import pl.pitula.doctorvisit.model.command.EditDoctorByAdminCommand;
import pl.pitula.doctorvisit.model.dto.DoctorDto;
import pl.pitula.doctorvisit.model.dto.DoctorFilterDto;
import pl.pitula.doctorvisit.model.dto.PatientDto;
import pl.pitula.doctorvisit.model.dto.PatientFilterDto;
import pl.pitula.doctorvisit.service.AdminService;
import pl.pitula.doctorvisit.service.DoctorService;
import pl.pitula.doctorvisit.service.PatientService;

@RestController
@RequestMapping("/api/v1/admins")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final DoctorService doctorService;
    private final PatientService patientService;

    @GetMapping("/doctors")
    public ResponseEntity<Page<DoctorDto>> getDoctors(@Valid @ModelAttribute DoctorFilterDto filter, @PageableDefault Pageable pageable) {
        return ResponseEntity.ok(doctorService.getAllDoctors(filter, false, pageable));
    }

    @GetMapping("/patients")
    public ResponseEntity<Page<PatientDto>> getPatients(@Valid @ModelAttribute PatientFilterDto filter, @PageableDefault Pageable pageable) {
        return ResponseEntity.ok(patientService.searchPatients(filter, pageable));
    }
    @PostMapping("/doctors")
    public ResponseEntity<DoctorDto> addNewDoctor(@Valid @RequestBody CreateDoctorByAdminCommand command) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createDoctor(command));
    }

    @PostMapping("/doctors/{doctorId}/locations/{locationId}")
    public ResponseEntity<DoctorDto> assignDoctorToLocation(@PathVariable Long doctorId, @PathVariable Long locationId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.assignDoctorToLocation(doctorId, locationId));
    }

    @PutMapping("/doctors/{id}")
    public ResponseEntity<DoctorDto> updateDoctor(@PathVariable Long id, @Valid @RequestBody EditDoctorByAdminCommand command) {
        return ResponseEntity.ok(adminService.updateDoctor(id, command));
    }

    @PatchMapping("/doctors/{id}/deactivate")
    public ResponseEntity<Void> deactivateDoctor(@PathVariable Long id) {
        adminService.deactivateDoctor(id);
        return ResponseEntity.noContent().build();
    }
}
