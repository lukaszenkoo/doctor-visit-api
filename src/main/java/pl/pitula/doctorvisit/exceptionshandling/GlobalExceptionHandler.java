package pl.pitula.doctorvisit.exceptionshandling;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


// Status codes:
// 400 - invalid request data (validation, time rules)
// 404 - requested resource does not exist
// 409 - request conflicts with the current state (taken slot, taken e-mail, inactive doctor, stale version)
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ---------- 400 Bad Request ----------

    // Rejected value is not returned on purpose: it could be a password.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex) {

        List<FieldError> invalidFields = ex.getBindingResult().getFieldErrors();

        List<FieldValidationError> fieldErrors = invalidFields.stream()
                .map(fieldError -> new FieldValidationError(
                        fieldError.getCode(),
                        "Validation Error",
                        fieldError.getField(),
                        null,
                        fieldError.getDefaultMessage()
                ))
                .toList();

        String message = invalidFields.stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        return ResponseEntity.badRequest().body(new ValidationErrorResponse("VALIDATION_ERROR", message, fieldErrors));
    }

    @ExceptionHandler(VisitTimeOutOfRangeException.class)
    public ResponseEntity<FieldValidationError> handleVisitTimeOutOfRangeException(
            VisitTimeOutOfRangeException ex) {

        FieldValidationError error = new FieldValidationError(
                "INVALID_TIME_RANGE",
                "VisitTimeOutOfRangeException",
                "visitTime",
                ex.getVisitStartTime(),
                ex.getMessage()
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(VisitInPastException.class)
    public ResponseEntity<FieldValidationError> handleVisitInPastException(
            VisitInPastException ex) {

        FieldValidationError error = new FieldValidationError(
                "VISIT_IN_PAST",
                "VisitInPastException",
                "visitTime",
                ex.getVisitStart(),
                ex.getMessage()
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(InvalidDateRangeException.class)
    public ResponseEntity<FieldValidationError> handleInvalidDateRangeException(
            InvalidDateRangeException ex) {

        FieldValidationError error = new FieldValidationError(
                "INVALID_DATE_RANGE",
                "InvalidDateRangeException",
                "dateFrom/dateTo",
                ex.getDateFrom() + " to " + ex.getDateTo(),
                ex.getMessage()
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(InvalidOldPasswordException.class)
    public ResponseEntity<FieldValidationError> handleInvalidOldPasswordException(
            InvalidOldPasswordException ex) {

        FieldValidationError error = new FieldValidationError(
                "INVALID_OLD_PASSWORD",
                "InvalidOldPasswordException",
                "oldPassword",
                null,
                ex.getMessage()
        );

        return ResponseEntity.badRequest().body(error);
    }

    // ---------- 404 Not Found ----------

    @ExceptionHandler(DoctorNotFoundException.class)
    public ResponseEntity<FieldValidationError> handleDoctorNotFoundException(
            DoctorNotFoundException ex) {

        FieldValidationError error = new FieldValidationError(
                "DOCTOR_NOT_FOUND",
                "DoctorNotFoundException",
                "doctorId",
                ex.getDoctorId(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(DoctorEmailNotFoundException.class)
    public ResponseEntity<FieldValidationError> handleDoctorEmailNotFoundException(
            DoctorEmailNotFoundException ex) {

        FieldValidationError error = new FieldValidationError(
                "DOCTOR_NOT_FOUND",
                "DoctorEmailNotFoundException",
                "mail",
                ex.getMail(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<FieldValidationError> handlePatientNotFoundException(
            PatientNotFoundException ex) {

        FieldValidationError error = new FieldValidationError(
                "PATIENT_NOT_FOUND",
                "PatientNotFoundException",
                "patientId",
                ex.getPatientId(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(PatientEmailNotFoundException.class)
    public ResponseEntity<FieldValidationError> handlePatientEmailNotFoundException(
            PatientEmailNotFoundException ex) {

        FieldValidationError error = new FieldValidationError(
                "PATIENT_NOT_FOUND",
                "PatientEmailNotFoundException",
                "mail",
                ex.getMail(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(VisitNotFoundException.class)
    public ResponseEntity<FieldValidationError> handleVisitNotFoundException(
            VisitNotFoundException ex) {

        FieldValidationError error = new FieldValidationError(
                "VISIT_NOT_FOUND",
                "VisitNotFoundException",
                "visitId",
                ex.getId(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(LocationNotFoundException.class)
    public ResponseEntity<FieldValidationError> handleLocationNotFoundException(
            LocationNotFoundException ex) {

        FieldValidationError error = new FieldValidationError(
                "LOCATION_NOT_FOUND",
                "LocationNotFoundException",
                "locationId",
                ex.getId(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // ---------- 409 Conflict ----------

    @ExceptionHandler(DoctorUnavailableException.class)
    public ResponseEntity<FieldValidationError> handleDoctorUnavailableException(
            DoctorUnavailableException ex) {

        FieldValidationError error = new FieldValidationError(
                "DOCTOR_UNAVAILABLE",
                "DoctorUnavailableException",
                "doctorId",
                ex.getDoctorId(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(PatientUnavailableException.class)
    public ResponseEntity<FieldValidationError> handlePatientUnavailableException(
            PatientUnavailableException ex) {

        FieldValidationError error = new FieldValidationError(
                "PATIENT_UNAVAILABLE",
                "PatientUnavailableException",
                "patientId",
                ex.getPatientId(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(EmailAlreadyExistException.class)
    public ResponseEntity<FieldValidationError> handleEmailAlreadyExistException(
            EmailAlreadyExistException ex) {

        FieldValidationError error = new FieldValidationError(
                "EMAIL_ALREADY_EXISTS",
                "EmailAlreadyExistException",
                "mail",
                ex.getMail(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(DoctorNotAvailableAtLocationException.class)
    public ResponseEntity<FieldValidationError> handleDoctorNotAvailableAtLocationException(
            DoctorNotAvailableAtLocationException ex) {

        FieldValidationError error = new FieldValidationError(
                "DOCTOR_NOT_AVAILABLE_AT_LOCATION",
                "DoctorNotAvailableAtLocationException",
                "locationId",
                ex.getLocationId(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(DoctorInactiveException.class)
    public ResponseEntity<FieldValidationError> handleDoctorInactiveException(
            DoctorInactiveException ex) {

        FieldValidationError error = new FieldValidationError(
                "DOCTOR_NO_LONGER_ACTIVE",
                "DoctorInactiveException",
                "doctorId",
                ex.getDoctorId(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    // Someone else saved the same record in the meantime (@Version mismatch).
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<FieldValidationError> handleOptimisticLockingFailureException(
            OptimisticLockingFailureException ex) {

        FieldValidationError error = new FieldValidationError(
                "OPTIMISTIC_LOCK_CONFLICT",
                "OptimisticLockingFailureException",
                "version",
                null,
                "The resource has been modified. Refresh the data and try again."
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
}