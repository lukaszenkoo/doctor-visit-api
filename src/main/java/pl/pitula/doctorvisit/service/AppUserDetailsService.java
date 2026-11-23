package pl.pitula.doctorvisit.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pl.pitula.doctorvisit.repository.AdminRepository;
import pl.pitula.doctorvisit.repository.DoctorRepository;
import pl.pitula.doctorvisit.repository.PatientRepository;
import pl.pitula.doctorvisit.repository.ReceptionRepository;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AdminRepository adminRepository;
    private final ReceptionRepository receptionRepository;

    @Override
    public UserDetails loadUserByUsername(String mail) throws UsernameNotFoundException {

        return patientRepository.findByMail(mail)
                .map(patient -> User.builder()
                        .username(patient.getMail())
                        .password(patient.getPassword())
                        .roles("PATIENT")
                        .build()
                )
                .orElseGet(() ->
                        doctorRepository.findByMail(mail)
                                .map(doctor -> User.builder()
                                        .username(doctor.getMail())
                                        .password(doctor.getPassword())
                                        .roles("DOCTOR")
                                        .disabled(!doctor.isActive())
                                        .build()
                                )
                                .orElseGet(() ->
                                        adminRepository.findByMail(mail)
                                                .map(admin -> User.builder()
                                                        .username(admin.getMail())
                                                        .password(admin.getPassword())
                                                        .roles("ADMIN")
                                                        .build())
                                                .orElseGet(() ->
                                                        receptionRepository.findByMail(mail)
                                                                .map(reception -> User.builder()
                                                                        .username(reception.getMail())
                                                                        .password(reception.getPassword())
                                                                        .roles("RECEPTION")
                                                                        .build()
                                                                )
                                                                .orElseThrow(() ->
                                                                        new UsernameNotFoundException("User not found with mail " + mail)


                                                                )
                                                )));
    }
}