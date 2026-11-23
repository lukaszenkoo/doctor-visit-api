package pl.pitula.doctorvisit.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.pitula.doctorvisit.model.command.CreatePatientByReceptionCommand;
import pl.pitula.doctorvisit.model.command.VisitCommand;
import pl.pitula.doctorvisit.model.dto.PatientDto;
import pl.pitula.doctorvisit.model.dto.PatientFilterDto;
import pl.pitula.doctorvisit.model.dto.VisitDto;

@Service
@RequiredArgsConstructor
public class ReceptionService {

    private final PatientService patientService;
    private final VisitService visitService;

    @Transactional(readOnly = true)
    public Page<PatientDto> getPatients(
            PatientFilterDto filter,
            Pageable pageable) {

        return patientService.searchPatients(
                filter,
                pageable
        );
    }

    @Transactional
    public PatientDto createPatient(CreatePatientByReceptionCommand command) {
        return patientService.createPatientByReception(command);
    }

    @Transactional
    public VisitDto createVisitForPatient(Long patientId, VisitCommand command) {
        return visitService.createVisitForExistingPatient(patientId, command);
    }
}