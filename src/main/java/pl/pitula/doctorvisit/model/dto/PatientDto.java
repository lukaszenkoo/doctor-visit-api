package pl.pitula.doctorvisit.model.dto;


import pl.pitula.doctorvisit.model.Patient;

public record PatientDto(Long id, String firstName, String lastName, String mail, String insuranceCompany, Long version) {
    public static PatientDto toDto(Patient patient) {
        return new PatientDto(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getMail(),
                patient.getInsuranceCompany(),
                patient.getVersion()
        );
    }
}
