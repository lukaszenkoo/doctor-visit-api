package pl.pitula.doctorvisit.model.command;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class CreatePatientByReceptionCommand {

    @NotBlank(message = "first name cannot be blank")
    @Size(max = 30, message = "first name can have max 30 characters")
    @Pattern(
            regexp = ValidationPatterns.PERSON_NAME,
            message = "first name can contain only letters; space, ' and - only between words"
    )
    private String firstName;

    @NotBlank(message = "last name cannot be blank")
    @Size(max = 30, message = "last name can have max 30 characters")
    @Pattern(
            regexp = ValidationPatterns.PERSON_NAME,
            message = "first name can contain only letters; space, ' and - only between words"
    )
    private String lastName;

    @NotNull(message = "birth date cannot be null")
    @Past(message = "birth date must be in the past")
    private LocalDate birthDate;

    @Email(message = "mail has invalid format")
    @Size(max = 50, message = "mail can have max 50 characters")
    private String mail;

    @NotBlank(message = "phone number cannot be blank")
    @Size(max = 20, message = "phone number can have max 20 characters")
    private String phoneNumber;

    @NotBlank(message = "insurance company cannot be blank")
    private String insuranceCompany;

    @NotBlank(message = "insurance number cannot be blank")
    @Size(max = 30, message = "insurance number can have max 30 characters")
    private String insuranceNumber;
}

