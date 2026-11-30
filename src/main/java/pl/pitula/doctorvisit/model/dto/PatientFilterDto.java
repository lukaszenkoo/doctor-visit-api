package pl.pitula.doctorvisit.model.dto;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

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

    @Size(max = 40, message = "last name can have max 40 characters")
    @Pattern(
            regexp = "[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß' -]*",
            message = "last name has invalid format"
    )
    private String lastName;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

    @Size(max = 30, message = "insurance number can have max 30 characters")
    @Pattern(
            regexp = "[0-9. -]*",
            message = "insurance number can contain only digits, dots, spaces and hyphens"
    )
    private String insuranceNumber;
}