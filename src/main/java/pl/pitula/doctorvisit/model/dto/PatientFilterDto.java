package pl.pitula.doctorvisit.model.dto;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PatientFilterDto {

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

    @Size(max = 50, message = "mail can have max 50 characters")

    private String mail;

    @Size(max = 50, message = "insurance company can have max 50 characters")
    @Pattern(
            regexp = "[a-zA-Z0-9ąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß .,'-]*",
            message = "insurance company contains invalid characters"
    )
    private String insuranceCompany;
}

