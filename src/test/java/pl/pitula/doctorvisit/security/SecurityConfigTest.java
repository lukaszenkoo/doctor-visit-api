package pl.pitula.doctorvisit.security;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Verifies the access rules from SecurityConfig, not business logic.
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {
    private static final String PATIENT = "patient@test.com";
    private static final String DOCTOR = "doctor@test.com";
    private static final String RECEPTIONIST = "reception@test.com";
    private static final String ADMIN = "admin@test.com";

    @Autowired
    private MockMvc mockMvc;

    // =========================================================
    // Anonymous user
    // =========================================================

    @Test
    @DisplayName("anonymous user cannot see visit list")
    void anonymousUserCannotSeeVisitList() throws Exception {
        mockMvc.perform(get("/api/v1/visits"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("anonymous user cannot book a visit as logged-in patient")
    void anonymousUserCannotBookVisit() throws Exception {
        mockMvc.perform(post("/api/v1/visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    // No @WithMockUser = anonymous user; this endpoint is permitAll().
    // The empty JSON object fails validation, so no visit is created.
    @Test
    @DisplayName("anonymous user can access booking without login")
    void anonymousUserCanAccessUnloggedBooking() throws Exception {
        mockMvc.perform(post("/api/v1/visits/unlogged")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(passesSecurity());
    }

    // =========================================================
    // GET /api/v1/visits - ADMIN and RECEPTION only
    // =========================================================

    @Test
    @WithMockUser(username = PATIENT, roles = "PATIENT")
    @DisplayName("patient cannot see visit list")
    void patientCannotSeeVisitList() throws Exception {
        mockMvc.perform(get("/api/v1/visits"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = DOCTOR, roles = "DOCTOR")
    @DisplayName("doctor cannot see visit list")
    void doctorCannotSeeVisitList() throws Exception {
        mockMvc.perform(get("/api/v1/visits"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = RECEPTIONIST, roles = "RECEPTION")
    @DisplayName("reception can see visit list")
    void receptionCanSeeVisitList() throws Exception {
        mockMvc.perform(get("/api/v1/visits"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    @DisplayName("admin can see visit list")
    void adminCanSeeVisitList() throws Exception {
        mockMvc.perform(get("/api/v1/visits"))
                .andExpect(status().isOk());
    }

    // =========================================================
    // POST /api/v1/visits - PATIENT only
    // =========================================================

    // The empty JSON object fails validation, so no visit is created.
    // The exact status depends on exception handling, so we only check that security let it through.
    @Test
    @WithMockUser(username = PATIENT, roles = "PATIENT")
    @DisplayName("patient can access visit booking")
    void patientCanAccessVisitBooking() throws Exception {
        mockMvc.perform(post("/api/v1/visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(passesSecurity());
    }

    @Test
    @WithMockUser(username = DOCTOR, roles = "DOCTOR")
    @DisplayName("doctor cannot book a visit as patient")
    void doctorCannotBookVisit() throws Exception {
        mockMvc.perform(post("/api/v1/visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = RECEPTIONIST, roles = "RECEPTION")
    @DisplayName("reception cannot book a visit as patient")
    void receptionCannotBookVisit() throws Exception {
        mockMvc.perform(post("/api/v1/visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    // There is no role hierarchy - ADMIN does not inherit PATIENT permissions.
    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    @DisplayName("admin cannot book a visit as patient")
    void adminCannotBookVisit() throws Exception {
        mockMvc.perform(post("/api/v1/visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    // =========================================================
    // /api/v1/receptions/**
    // =========================================================

    @Test
    @WithMockUser(username = PATIENT, roles = "PATIENT")
    @DisplayName("patient cannot access reception endpoints")
    void patientCannotAccessReception() throws Exception {
        mockMvc.perform(get("/api/v1/receptions/patients"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = DOCTOR, roles = "DOCTOR")
    @DisplayName("doctor cannot access reception endpoints")
    void doctorCannotAccessReception() throws Exception {
        mockMvc.perform(get("/api/v1/receptions/patients"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = RECEPTIONIST, roles = "RECEPTION")
    @DisplayName("reception can access reception endpoints")
    void receptionCanAccessReception() throws Exception {
        mockMvc.perform(get("/api/v1/receptions/patients"))
                .andExpect(status().isOk());
    }

    // =========================================================
    // /api/v1/admins/**
    // =========================================================

    @Test
    @WithMockUser(username = PATIENT, roles = "PATIENT")
    @DisplayName("patient cannot access admin endpoints")
    void patientCannotAccessAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/admins/doctors"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = DOCTOR, roles = "DOCTOR")
    @DisplayName("doctor cannot access admin endpoints")
    void doctorCannotAccessAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/admins/doctors"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = RECEPTIONIST, roles = "RECEPTION")
    @DisplayName("reception cannot access admin endpoints")
    void receptionCannotAccessAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/admins/doctors"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    @DisplayName("admin can access admin endpoints")
    void adminCanAccessAdmin() throws Exception {
        mockMvc.perform(get("/api/v1/admins/doctors"))
                .andExpect(status().isOk());
    }

    // =========================================================
    // anyRequest().denyAll()
    // =========================================================

    @Test
    @WithMockUser(username = ADMIN, roles = "ADMIN")
    @DisplayName("unknown endpoint is denied even for admin")
    void unknownEndpointIsDenied() throws Exception {
        mockMvc.perform(get("/api/v1/something-not-configured"))
                .andExpect(status().isForbidden());
    }

    // Security let the request through = response is neither 401 nor 403.
    private static ResultMatcher passesSecurity() {
        return result -> assertThat(result.getResponse().getStatus())
                .as("request should pass security")
                .isNotIn(401, 403);
    }
}