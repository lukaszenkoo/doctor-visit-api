package pl.pitula.doctorvisit.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.pitula.doctorvisit.model.Doctor;

import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByMail(String mail);

    boolean existsByMail(String mail);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Doctor d WHERE d.id = :doctorId")
    Optional<Doctor> lockDoctorById(@Param("doctorId") Long doctorId);

    @Query("""
            SELECT d
            FROM Doctor d
            LEFT JOIN FETCH d.location
            WHERE (
                :firstName IS NULL
                OR LOWER(d.firstName) LIKE CONCAT('%', LOWER(:firstName), '%')
            )
            AND (
                :lastName IS NULL
                OR LOWER(d.lastName) LIKE CONCAT('%', LOWER(:lastName), '%')
            )
            AND (
                :specialty IS NULL
                OR d.specialty = :specialty
            )
            AND (
                :locationId IS NULL
                OR d.location.id = :locationId
                )
            AND (
                 :onlyActive = false
                OR d.active = true
            )
            """)
    Page<Doctor> findDoctorsByCriteria(
            @Param("firstName") String firstName,
            @Param("lastName") String lastName,
            @Param("specialty") Doctor.Specialty specialty,
            @Param("locationId") Long locationId,
            @Param("onlyActive") boolean onlyActive,
            Pageable pageable
    );
}
