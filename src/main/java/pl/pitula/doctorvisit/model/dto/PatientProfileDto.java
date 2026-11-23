package pl.pitula.doctorvisit.model.dto;
import pl.pitula.doctorvisit.model.Patient;

import java.time.LocalDate;

public record PatientProfileDto(Long id,
                                String firstName,
                                String lastName,
                                LocalDate birthDate,
                                String email,
                                String phoneNumber,
                                String insuranceCompany,
                                String insuranceNumber,
                                Long version) {

    public static PatientProfileDto toDto(Patient patient) {
        return new PatientProfileDto(patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getBirthDate(),
                patient.getMail(),
                patient.getPhoneNumber(),
                patient.getInsuranceCompany(),
                patient.getInsuranceNumber(),
                patient.getVersion());
    }
}
