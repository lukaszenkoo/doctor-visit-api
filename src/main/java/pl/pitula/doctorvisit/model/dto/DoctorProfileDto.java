package pl.pitula.doctorvisit.model.dto;

import pl.pitula.doctorvisit.model.Doctor;

public record DoctorProfileDto(String firstName, String lastName, String mail, String specialty) {

    public static DoctorProfileDto toDto(Doctor doctor) {
        return new DoctorProfileDto(
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getMail(),
                doctor.getSpecialty().getDisplayName());
    }
}

