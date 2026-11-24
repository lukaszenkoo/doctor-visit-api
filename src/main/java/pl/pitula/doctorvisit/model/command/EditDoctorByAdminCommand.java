package pl.pitula.doctorvisit.model.command;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.pitula.doctorvisit.model.Doctor;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EditDoctorByAdminCommand {

    @NotBlank(message = "first name cannot be blank")
    @Size(max = 30, message = "first name can have max 30 characters")
    @Pattern(
            regexp = ValidationPatterns.PERSON_NAME,
            message = "first name can contain only letters; space, ' and - only between words"
    )
    private String firstName;

    @NotBlank(message = "last name cannot be blank")
    @Size(max = 40, message = "last name can have max 40 characters")
    @Pattern(
            regexp = ValidationPatterns.PERSON_NAME,
            message = "first name can contain only letters; space, ' and - only between words"
    )
    private String lastName;

    @NotNull(message = "specialty cannot be null")
    private Doctor.Specialty specialty;

    @NotNull(message = "version cannot be null")
    private Long version;
}
