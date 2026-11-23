package pl.pitula.doctorvisit.model;
import jakarta.persistence.*;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String city;
    private String street;
    private String postalCode;
    private String phoneNumber;
    private String mail;
    @OneToMany(mappedBy = "location")
    private Set<Doctor> doctors = new HashSet<>();
    @OneToMany(mappedBy = "location")
    private Set<Visit> visits = new HashSet<>();

    public void assignDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor doesnt exist");
        }
        if (doctor.getLocation() != null) {
            doctor.getLocation().getDoctors().remove(doctor);
        }
        doctor.setLocation(this);
        this.getDoctors().add(doctor);
    }
}
