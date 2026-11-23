package pl.pitula.doctorvisit.model.dto;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.pitula.doctorvisit.model.Doctor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DoctorFilterDto {

    @Size(max = 30, message = "first name can have max 30 characters")
    @Pattern(
            regexp = "[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß' -]*",
            message = "first name has invalid format"
    )
    private String firstName;

    @Size(max = 30, message = "last name can have max 30 characters")
    @Pattern(
            regexp = "[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß' -]*",
            message = "last name has invalid format"
    )
    private String lastName;

    private Doctor.Specialty specialty;

    private Long locationId;
}
