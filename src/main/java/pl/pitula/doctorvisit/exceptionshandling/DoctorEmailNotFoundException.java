package pl.pitula.doctorvisit.exceptionshandling;
import lombok.Getter;

@Getter
public class DoctorEmailNotFoundException extends RuntimeException {
    private final String mail;

    public DoctorEmailNotFoundException(String mail) {
        super("Patient with mail " + mail + " not found");
        this.mail = mail;
    }
}
