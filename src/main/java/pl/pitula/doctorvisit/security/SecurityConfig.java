package pl.pitula.doctorvisit.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import pl.pitula.doctorvisit.service.AppUserDetailsService;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final AppUserDetailsService service;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();

        provider.setUserDetailsService(service);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        // --- publiczne ---
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/*.html").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers("/api/v1/visits/unlogged").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/locations").permitAll()

                        // --- wizyty ---
                        .requestMatchers(HttpMethod.POST, "/api/v1/visits")
                        .hasRole("PATIENT")
                        .requestMatchers(HttpMethod.GET, "/api/v1/visits")
                        .hasAnyRole("ADMIN", "RECEPTION")

                        // --- lekarze: wyszukiwarka i wolne terminy (wiele ról) ---
                        // MUSZĄ być przed /api/v1/doctors/**
                        .requestMatchers(HttpMethod.GET, "/api/v1/doctors")
                        .hasAnyRole("PATIENT", "DOCTOR", "ADMIN", "RECEPTION")
                        .requestMatchers(HttpMethod.GET, "/api/v1/doctors/*/available-slots")
                        .hasAnyRole("PATIENT", "DOCTOR", "ADMIN", "RECEPTION")

                        // --- panele poszczególnych ról ---
                        .requestMatchers("/api/v1/admins/**")
                        .hasRole("ADMIN")
                        .requestMatchers("/api/v1/receptions/**")
                        .hasAnyRole("RECEPTION", "ADMIN")
                        .requestMatchers("/api/v1/doctors/**")
                        .hasRole("DOCTOR")
                        .requestMatchers("/api/v1/patients/**")
                        .hasRole("PATIENT")

                        // --- wszystko inne zablokowane ---
                        .anyRequest()
                        .denyAll()
                )

                .headers(headers -> headers
                        .frameOptions(
                                HeadersConfigurer.FrameOptionsConfig::sameOrigin
                        )
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwtConfigurer ->
                                jwtConfigurer.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        return http.build();
    }

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${jwt.secret}") String secret) {

        SecretKey secretKey = new SecretKeySpec(
                secret.getBytes(),
                "HmacSHA256"
        );

        return NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return converter;
    }
}

