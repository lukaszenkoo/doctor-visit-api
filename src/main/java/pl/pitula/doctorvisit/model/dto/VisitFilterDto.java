package pl.pitula.doctorvisit.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;
import java.time.LocalDate;

@AllArgsConstructor
@Getter
@Setter
public class VisitFilterDto {


    @Length(max = 30, message = "doctor name can have max 30 characters")
    @Pattern(
            regexp = "[a-zA-Z0-9ąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß .,'-]*",
            message = "doctor name can contain only letters, numbers and special characters . , -")
    private String doctorName;

    @Length(max = 30, message = "patient name can have max 30 characters")
    @Pattern(
            regexp = "[a-zA-Z0-9ąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß .,'-]*",
            message = "patient name can contain only letters, numbers and special characters . , -")
    private String patientName;

    @Length(max = 80, message = "reason can have max 80 characters")
    @Pattern(
            regexp = "[a-zA-Z0-9ąćęłńóśźżĄĆĘŁŃÓŚŹŻäöüÄÖÜß .,'-]*",
            message = "reason can contain only letters, numbers and special characters . , -")
    private String reason;

    private LocalDate dateFrom;
    private LocalDate dateTo;
}

