package pl.pitula.doctorvisit.model.command;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordCommand {
    @NotBlank(message = "password cannot be blank")
    private String oldPassword;
    @NotBlank(message = "password cannot be blank")
    @Size(min = 8, max = 72, message = "password must have between 8 and 72 characters")
    private String newPassword;
}
