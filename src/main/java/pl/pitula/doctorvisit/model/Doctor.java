package pl.pitula.doctorvisit.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    @Enumerated(EnumType.STRING)
    private Specialty specialty;
    private String mail;
    private String password;
    @OneToMany(mappedBy = "doctor")
    private Set<Visit> visits = new HashSet<>();
    @ManyToOne()
    @JoinColumn(name = "location_id")
    private Location location;
    private boolean active = true;
    @Version
    private Long version;

    public Doctor(String firstName, String lastName, Specialty specialty) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.specialty = specialty;
    }

    public Doctor(Doctor doctor) {
        this.id = doctor.getId();
        this.firstName = doctor.getFirstName();
        this.lastName = doctor.getLastName();
        this.specialty = doctor.getSpecialty();
        this.mail = doctor.getMail();
        this.password = doctor.getPassword();
        this.visits = doctor.getVisits();
        this.location = doctor.getLocation();
        this.active = doctor.isActive();
        this.version = doctor.getVersion();
    }

    @Getter
    public enum Specialty {
        GENERAL_MEDICINE("Allgemeine Innere Medizin"),
        CARDIOLOGY("Kardiologie"),
        DERMATOLOGY("Dermatologie"),
        GYNECOLOGY("Gynäkologie und Geburtshilfe"),
        PEDIATRICS("Kinder und Jugendmedizin"),
        ORTHOPEDICS("Orthopädie"),
        ENDOCRINOLOGY("Endokrinologie"),
        NEUROLOGY("Neurologie");

        private final String displayName;

        Specialty(String displayName) {
            this.displayName = displayName;
        }

    }
}


