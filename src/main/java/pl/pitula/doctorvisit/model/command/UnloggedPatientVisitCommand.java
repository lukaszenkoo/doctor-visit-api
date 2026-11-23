package pl.pitula.doctorvisit.model.command;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UnloggedPatientVisitCommand {

    @NotBlank(message = "first name cannot be blank")
    @Size(max = 30, message = "first name can have max 30 characters")
    @Pattern(
            regexp = "[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß' -]+",
            message = "first name can contain only letters, spaces, apostrophes and hyphens"
    )
    private String firstName;

    @NotBlank(message = "last name cannot be blank")
    @Size(max = 40, message = "last name can have max 40 characters")
    @Pattern(
            regexp = "[a-zA-ZąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß' -]+",
            message = "last name can contain only letters, spaces, apostrophes and hyphens"
    )
    private String lastName;

    @NotNull(message = "birth date cannot be null")
    @Past(message = "birth date must be in the past")
    private LocalDate birthDate;


    @Email(message = "mail has invalid format")
    @Size(max = 100, message = "mail can have max 100 characters")
    private String mail;

    @NotBlank(message = "phone number cannot be blank")
    @Size(max = 20, message = "phone number can have max 20 characters")
    @Pattern(
            regexp = "[+0-9 ]+",
            message = "phone number can contain only digits, spaces and +"
    )
    private String phoneNumber;

    @NotBlank(message = "insurance company cannot be blank")
    @Size(max = 50, message = "insurance company can have max 50 characters")
    @Pattern(
            regexp = "[a-zA-Z0-9ąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß .,'-]+",
            message = "insurance company contains invalid characters"
    )
    private String insuranceCompany;

    @NotBlank(message = "insurance number cannot be blank")
    @Size(max = 30, message = "insurance number can have max 30 characters")
    @Pattern(
            regexp = "[0-9. -]+",
            message = "insurance number can contain only digits, dots, spaces and hyphens"
    )
    private String insuranceNumber;

    @NotNull(message = "doctor id cannot be null")
    private Long doctorId;

    @NotNull(message = "visit date cannot be null")
    @FutureOrPresent(message = "visit date must be in the present or future")
    private LocalDate date;

    @NotNull(message = "visit time cannot be null")
    private LocalTime visitTime;

    @NotBlank(message = "reason cannot be blank")
    @Size(max = 200, message = "reason can have max 200 characters")
    private String reason;

    @NotNull(message = "location id cannot be null")
    private Long locationId;



    public VisitCommand toVisitCommand() {
        return new VisitCommand(
                doctorId,
                date,
                visitTime,
                reason,
                locationId
        );
    }
}

