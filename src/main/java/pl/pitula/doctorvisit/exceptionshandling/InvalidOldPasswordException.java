package pl.pitula.doctorvisit.exceptionshandling;

public class InvalidOldPasswordException extends RuntimeException {
    public InvalidOldPasswordException() {
        super("Old password is incorrect");
    }
}

