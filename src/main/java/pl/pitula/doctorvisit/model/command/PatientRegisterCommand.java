package pl.pitula.doctorvisit.model.command;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientRegisterCommand {
    @NotBlank(message = "first name cannot be blank")
    @Length(max = 30, message = "first name can have max 30 characters")
    @Pattern(
            regexp = ValidationPatterns.PERSON_NAME,
            message = "first name can contain only letters; space, ' and - only between words"
    )
    private String firstName;
    @NotBlank(message = "last name cannot be blank")
    @Length(max = 40, message = "last name can have max 40 characters")
    @Pattern(
            regexp = ValidationPatterns.PERSON_NAME,
            message = "last name can contain only letters; space, ' and - only between words"
    )
    private String lastName;

    @NotNull(message = "birth date cannot be null")
    @Past(message = "birth date must be in the past")
    private LocalDate birthDate;

    @NotBlank(message = "email cannot be blank")
    @Email(message = "email has invalid format")
    @Length(max = 100, message = "mail can have max 100 characters")

    private String mail;
    @NotBlank(message = "password cannot be blank")
    @Size(min = 8, max = 72, message = "password must have between 8 and 72 characters")

    private String password;
    @NotBlank(message = "phone number cannot be blank")
    @Length(max = 20, message = "phone number can have max 20 characters")
    @Pattern(
            regexp = "[+0-9 ]*",
            message = "phone number contains invalid characters"
    )
    private String phoneNumber;
    @NotBlank
    private String insuranceCompany;
    @NotBlank(message = "insurance number cannot be blank")
    @Length(max = 30, message = "insurance number can have max 30 characters")
    @Pattern(
            regexp = "[0-9. -]*",
            message = "insurance number contains invalid characters"
    )
    private String insuranceNumber;
}
