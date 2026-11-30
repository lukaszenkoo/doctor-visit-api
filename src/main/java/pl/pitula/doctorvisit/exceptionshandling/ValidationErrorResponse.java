package pl.pitula.doctorvisit.exceptionshandling;

import java.util.List;

public record ValidationErrorResponse(String code, String message, List<FieldValidationError> errors) {
}
