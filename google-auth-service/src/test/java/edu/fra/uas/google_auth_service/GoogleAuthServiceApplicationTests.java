package edu.fra.uas.google_auth_service;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GoogleAuthServiceApplicationTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void contextLoads() {
        // Prüft, ob der Application Context erfolgreich startet [3]
    }

    // TEST 1: Login-Endpunkt prüfen
    @Test
    void testLoginEndpoint_ReturnsAuthUrl() throws Exception {
        mockMvc.perform(get("/auth/login"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.authorizationUrl", containsString("accounts.google.com")))
            .andExpect(jsonPath("$.state").exists())
            .andExpect(jsonPath("$.codeVerifier").exists()); // Prüft PKCE-Daten [4, 5]
    }

    // TEST 2: Health-Check prüfen
    @Test
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/auth/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"))
            .andExpect(jsonPath("$.service").value("google-auth-service"));
    }

    // TEST 3: Zugriff ohne Token verweigern
    @Test
    void testUserEndpoint_WithoutToken_IsForbidden() throws Exception {
        mockMvc.perform(get("/auth/user"))
            .andExpect(status().isForbidden()); // Security Filter blockiert ohne JWT [8, 9]
    }

    // TEST 4: Token-Validierung (Format-Check)
    @Test
    void testValidateEndpoint_InvalidToken() throws Exception {
        String invalidTokenJson = "{\"token\": \"not-a-valid-jwt\"}";
        
        mockMvc.perform(post("/auth/validate")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidTokenJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valid").value(false))
            .andExpect(jsonPath("$.error").exists()); // Validierung schlägt korrekt fehl [10, 11]
    }
}
