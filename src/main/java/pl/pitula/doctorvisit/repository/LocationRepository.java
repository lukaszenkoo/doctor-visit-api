package pl.pitula.doctorvisit.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.pitula.doctorvisit.model.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {


}
