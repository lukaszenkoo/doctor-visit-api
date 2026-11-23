package pl.pitula.doctorvisit.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.pitula.doctorvisit.model.Admin;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    Optional<Admin> findByMail(String mail);

}
