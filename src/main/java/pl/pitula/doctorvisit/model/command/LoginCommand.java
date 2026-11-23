package pl.pitula.doctorvisit.model.command;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginCommand {

    @NotBlank(message = "email cannot be blank")
    @Email(message = "email has invalid format")
    private String mail;
    @NotBlank(message = "password cannot be blank")
    private String password;
}

