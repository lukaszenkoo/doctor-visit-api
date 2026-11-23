package pl.pitula.doctorvisit.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.pitula.doctorvisit.model.Reception;

import java.util.Optional;

public interface ReceptionRepository extends JpaRepository<Reception, Long> {

    Optional<Reception> findByMail(String mail);
}
