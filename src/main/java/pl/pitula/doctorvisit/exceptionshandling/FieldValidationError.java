package pl.pitula.doctorvisit.exceptionshandling;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class FieldValidationError {
    private String errorCode;
    private String errorType;
    private String field;
    private Object rejectedValue;
    private String message;
}

