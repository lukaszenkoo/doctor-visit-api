package pl.pitula.doctorvisit.exceptionshandling;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<FieldValidationError>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {

        List<FieldValidationError> errors = new ArrayList<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.add(new FieldValidationError(
                    fieldError.getCode(),
                    "Validation Error",
                    fieldError.getField(),
                    fieldError.getRejectedValue(),
                    fieldError.getDefaultMessage()
            ));
        }
        return new ResponseEntity<>(errors, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(DoctorUnavailableException.class)
    public ResponseEntity<Object> handleDoctorUnavailableException(DoctorUnavailableException ex) {
        FieldValidationError error = new FieldValidationError(
                "DOCTOR_UNAVAILABLE",
                "DoctorUnavailableException",
                "doctorId",
                ex.getDoctorId(),
                ex.getMessage()
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(PatientUnavailableException.class)
    public ResponseEntity<Object> handlePatientUnavailableException(PatientUnavailableException ex) {
        FieldValidationError error = new FieldValidationError(
                "PATIENT_UNAVAILABLE",
                "PatientUnavailableException",
                "patientId",
                ex.getPatientId(),
                ex.getMessage()
        );
        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(VisitTimeOutOfRangeException.class)
    public ResponseEntity<FieldValidationError> handleVisitTimeOutOfRangeException(VisitTimeOutOfRangeException ex) {

        FieldValidationError error = new FieldValidationError(
                "INVALID_TIME_RANGE",
                "VisitTimeOutOfRangeException",
                "visitTime",
                ex.getVisitStartTime(),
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
        return ResponseEntity.badRequest().body(error);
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
        return ResponseEntity.badRequest().body(error);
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
        return ResponseEntity.badRequest().body(error);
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
        return ResponseEntity.badRequest().body(error);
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
        return ResponseEntity.badRequest().body(error);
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

    @ExceptionHandler(VisitInPastException.class)
    public ResponseEntity<FieldValidationError> handleVisitInPastException(VisitInPastException ex) {
        FieldValidationError error = new FieldValidationError(
                "VISIT_IN_PAST",
                "VisitInPastException",
                "visitTime",
                ex.getVisitStart(),
                ex.getMessage()
        );
        return ResponseEntity.badRequest().body(error);
    }
}