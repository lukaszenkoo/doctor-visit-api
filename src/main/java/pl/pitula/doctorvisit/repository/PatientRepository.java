package pl.pitula.doctorvisit.repository;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.pitula.doctorvisit.model.Patient;

import java.time.LocalDate;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByMail(String mail);

    boolean existsByMail(String mail);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Patient p WHERE p.mail = :mail")
    Optional<Patient> lockPatientByMail(@Param("mail") String mail);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Patient p WHERE p.id = :patientId")
    Optional<Patient> lockPatientById(@Param("patientId") Long patientId);

    @Query("""
        SELECT p
        FROM Patient p
        WHERE (
            :firstName IS NULL
            OR LOWER(p.firstName) LIKE CONCAT('%', LOWER(:firstName), '%')
        )
        AND (
            :lastName IS NULL
            OR LOWER(p.lastName) LIKE CONCAT('%', LOWER(:lastName), '%')
        )
        AND (
            :mail IS NULL
            OR LOWER(p.mail) LIKE CONCAT('%', LOWER(:mail), '%')
        )
        AND (
            :insuranceCompany IS NULL
            OR LOWER(p.insuranceCompany) LIKE CONCAT('%', LOWER(:insuranceCompany), '%')
        )
        """)
    Page<Patient> findPatientsByCriteria(
            @Param("firstName") String firstName,
            @Param("lastName") String lastName,
            @Param("mail") String mail,
            @Param("insuranceCompany") String insuranceCompany,
            Pageable pageable
    );

    @Query("""
            SELECT p
            FROM Patient p
            WHERE LOWER(p.firstName) = LOWER(:firstName)
              AND LOWER(p.lastName) = LOWER(:lastName)
              AND p.birthDate = :birthDate
              AND p.insuranceNumber = :insuranceNumber
            """)
    Optional<Patient> findByFirstNameAndLastNameAndBirthDateAndInsuranceNumber(
            @Param("firstName") String firstName,
            @Param("lastName") String lastName,
            @Param("birthDate") LocalDate birthDate,
            @Param("insuranceNumber") String insuranceNumber
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p
            FROM Patient p
            WHERE LOWER(p.firstName) = LOWER(:firstName)
              AND LOWER(p.lastName) = LOWER(:lastName)
              AND p.birthDate = :birthDate
              AND p.insuranceNumber = :insuranceNumber
            """)
    Optional<Patient> lockPatientByPersonalData(
            @Param("firstName") String firstName,
            @Param("lastName") String lastName,
            @Param("birthDate") LocalDate birthDate,
            @Param("insuranceNumber") String insuranceNumber
    );
}

