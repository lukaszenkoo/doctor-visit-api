package pl.pitula.doctorvisit.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String mail;
    private String password;
    private String phoneNumber;
    private String insuranceCompany;
    private String insuranceNumber;
    @OneToMany(mappedBy = "patient")
    private Set<Visit> visits = new HashSet<>();
    @Version
    private Long version;

    public Patient(String firstName, String lastName, LocalDate birthDate, String mail, String password, String phoneNumber, String insuranceCompany, String insuranceNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.mail = mail;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.insuranceCompany = insuranceCompany;
        this.insuranceNumber = insuranceNumber;
    }

    public Patient(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;

    }

    public Patient(String firstName, String lastName, LocalDate birthDate, String mail, String phoneNumber, String insuranceCompany, String insuranceNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.mail = mail;
        this.phoneNumber = phoneNumber;
        this.insuranceCompany = insuranceCompany;
        this.insuranceNumber = insuranceNumber;
    }


    public Patient(Patient patient) {
        this.id = patient.getId();
        this.firstName = patient.getFirstName();
        this.lastName = patient.getLastName();
        this.birthDate = patient.getBirthDate();
        this.mail = patient.getMail();
        this.password = patient.getPassword();
        this.phoneNumber = patient.getPhoneNumber();
        this.insuranceCompany = patient.getInsuranceCompany();
        this.insuranceNumber = patient.getInsuranceNumber();
        this.visits = patient.getVisits();
        this.version = patient.getVersion();
    }
}