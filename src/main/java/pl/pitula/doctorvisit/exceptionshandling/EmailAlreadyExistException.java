package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class EmailAlreadyExistException extends RuntimeException {
    private final String mail;

    public EmailAlreadyExistException(String mail) {
        super(mail + " Mail is already in use");
        this.mail = mail;
    }
}


