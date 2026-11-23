package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class PatientEmailNotFoundException extends RuntimeException {
    private final String mail;

    public PatientEmailNotFoundException(String mail) {
        super("Patient with mail " + mail + " not found");
        this.mail = mail;
    }
}
