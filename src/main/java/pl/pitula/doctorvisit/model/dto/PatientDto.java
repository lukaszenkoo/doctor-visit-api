package pl.pitula.doctorvisit.model.dto;


import pl.pitula.doctorvisit.model.Patient;

import java.time.LocalDate;

public record PatientDto(Long id, String firstName, String lastName, LocalDate birthDate, String mail, String phoneNumber, String insuranceCompany, String insuranceNumber, Long version) {
    public static PatientDto toDto(Patient patient) {
        return new PatientDto(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getBirthDate(),
                patient.getMail(),
                patient.getPhoneNumber(),
                patient.getInsuranceCompany(),
                patient.getInsuranceNumber(),
                patient.getVersion()
        );
    }
}
