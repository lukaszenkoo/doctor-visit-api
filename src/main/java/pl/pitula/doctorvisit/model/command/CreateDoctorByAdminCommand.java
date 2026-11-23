package pl.pitula.doctorvisit.model.command;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.pitula.doctorvisit.model.Doctor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateDoctorByAdminCommand {

    @NotBlank(message = "first name cannot be blank")
    @Size(max = 30, message = "first name can have max 30 characters")
    @Pattern(
            regexp = "[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß' -]*",
            message = "first name can contain only letters, spaces, apostrophes and hyphens"
    )
    private String firstName;

    @NotBlank(message = "last name cannot be blank")
    @Size(max = 40, message = "last name can have max 40 characters")
    @Pattern(
            regexp = "[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß' -]*",
            message = "last name can contain only letters, spaces, apostrophes and hyphens"
    )
    private String lastName;

    @NotNull(message = "specialty cannot be null")
    private Doctor.Specialty specialty;

    @NotBlank(message = "mail cannot be blank")
    @Email(message = "mail has invalid format")
    @Size(max = 100, message = "mail can have max 100 characters")
    private String mail;

    @NotBlank(message = "password cannot be blank")
    @Size(
            min = 8,
            max = 72,
            message = "password must contain between 8 and 72 characters"
    )
    private String temporaryPassword;
}
