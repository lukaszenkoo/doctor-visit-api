package pl.pitula.doctorvisit.model.dto;
import pl.pitula.doctorvisit.model.Doctor;

public record DoctorDto (Long id,
                         String firstName,
                         String lastName,
                         String displayName,
                         Long locationId,
                         boolean active,
                         Long version) {

    public static DoctorDto toDto (Doctor doctor) {

        Long locationId = null;
        if (doctor.getLocation() != null) {
            locationId = doctor.getLocation().getId();
        }
        return new DoctorDto(
                doctor.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getSpecialty().getDisplayName(),
                locationId,
                doctor.isActive(),
                doctor.getVersion()
        );
    }
}
