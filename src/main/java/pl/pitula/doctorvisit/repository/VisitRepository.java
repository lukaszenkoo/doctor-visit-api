package pl.pitula.doctorvisit.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.pitula.doctorvisit.model.Visit;
import pl.pitula.doctorvisit.model.dto.DoctorVisitDto;
import pl.pitula.doctorvisit.model.dto.VisitDto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    @Query("SELECT v FROM Visit v WHERE v.doctor.id = :doctorId AND v.startDate < :endDate AND v.endDate > :startDate")
    List<Visit> findOverlappingVisitsForDoctor(
            @Param("doctorId") Long doctorId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("SELECT v FROM Visit v WHERE v.patient.id = :patientId AND v.startDate < :endDate AND v.endDate > :startDate")
    List<Visit> findOverlappingVisitsForPatient(
            @Param("patientId") Long patientId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    @Query("""
            SELECT new pl.pitula.doctorvisit.model.dto.VisitDto(
                d.firstName, d.lastName, v.startDate, v.reason)
            FROM Visit v
            JOIN v.doctor d
            JOIN v.patient p
            WHERE (
                :doctorName IS NULL
                OR LOWER(d.firstName) LIKE CONCAT('%', LOWER(:doctorName), '%')
                OR LOWER(d.lastName) LIKE CONCAT('%', LOWER(:doctorName), '%')
            )
            AND (
                :patientName IS NULL
                OR LOWER(p.firstName) LIKE CONCAT('%', LOWER(:patientName), '%')
                OR LOWER(p.lastName) LIKE CONCAT('%', LOWER(:patientName), '%')
            )
            AND (:reason IS NULL OR LOWER(v.reason) LIKE CONCAT('%', LOWER(:reason), '%'))
            AND (
                (:dateFrom IS NULL AND :dateTo IS NULL)
                OR (
                    (:dateFrom IS NULL OR v.startDate >= :dateFrom)
                    AND (:dateTo IS NULL OR v.startDate <= :dateTo)
                )
            )
            """)
    Page<VisitDto> findVisitsByCriteria(
            @Param("doctorName") String doctorName,
            @Param("patientName") String patientName,
            @Param("reason") String reason,
            @Param("dateFrom") LocalDateTime dateFrom,
            @Param("dateTo") LocalDateTime dateTo,
            Pageable pageable
    );

    @Query("""
            SELECT new pl.pitula.doctorvisit.model.dto.DoctorVisitDto(
                p.firstName, p.lastName, v.startDate, v.reason)
            FROM Visit v
            JOIN v.doctor d
            JOIN v.patient p
            WHERE d.mail = :mail
              AND (
                    :patientName IS NULL
                    OR LOWER(p.firstName) LIKE CONCAT('%', LOWER(:patientName), '%')
                    OR LOWER(p.lastName) LIKE CONCAT('%', LOWER(:patientName), '%')
              )
              AND (:reason IS NULL OR LOWER(v.reason) LIKE CONCAT('%', LOWER(:reason), '%'))
              AND (
                    (:dateFrom IS NULL AND :dateTo IS NULL)
                    OR (
                        (:dateFrom IS NULL OR v.startDate >= :dateFrom)
                        AND (:dateTo IS NULL OR v.startDate <= :dateTo)
                    )
              )
            """)
    Page<DoctorVisitDto> findDoctorVisitsByCriteria(
            @Param("mail") String mail,
            @Param("patientName") String patientName,
            @Param("reason") String reason,
            @Param("dateFrom") LocalDateTime dateFrom,
            @Param("dateTo") LocalDateTime dateTo,
            Pageable pageable
    );

    @Query("""
            SELECT new pl.pitula.doctorvisit.model.dto.VisitDto(
                d.firstName, d.lastName, v.startDate, v.reason)
            FROM Visit v
            JOIN v.doctor d
            JOIN v.patient p
            WHERE p.mail = :mail
              AND (
                    :doctorName IS NULL
                    OR LOWER(d.firstName) LIKE CONCAT('%', LOWER(:doctorName), '%')
                    OR LOWER(d.lastName) LIKE CONCAT('%', LOWER(:doctorName), '%')
              )
              AND (:reason IS NULL OR LOWER(v.reason) LIKE CONCAT('%', LOWER(:reason), '%'))
              AND (
                    (:dateFrom IS NULL AND :dateTo IS NULL)
                    OR (
                        (:dateFrom IS NULL OR v.startDate >= :dateFrom)
                        AND (:dateTo IS NULL OR v.startDate <= :dateTo)
                    )
              )
            """)
    Page<VisitDto> findPatientVisitsByCriteria(
            @Param("mail") String mail,
            @Param("doctorName") String doctorName,
            @Param("reason") String reason,
            @Param("dateFrom") LocalDateTime dateFrom,
            @Param("dateTo") LocalDateTime dateTo,
            Pageable pageable
    );

    @Query("""
            SELECT v
            FROM Visit v
            WHERE v.id = :visitId
              AND v.patient.mail = :mail
            """)
    Optional<Visit> findPatientVisitByIdAndMail(
            @Param("visitId") Long visitId,
            @Param("mail") String mail
    );

    @Query("""
            SELECT v
            FROM Visit v
            WHERE v.doctor.id = :doctorId
              AND v.startDate >= :dayStart
              AND v.startDate < :dayEnd
            ORDER BY v.startDate
            """)
    List<Visit> findDoctorVisitsForDay(
            @Param("doctorId") Long doctorId,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd
    );
}

