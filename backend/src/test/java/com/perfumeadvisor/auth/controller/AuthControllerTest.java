package com.perfumeadvisor.auth.controller;

import com.perfumeadvisor.auth.config.SecurityConfig;
import com.perfumeadvisor.auth.dto.UserResponse;
import com.perfumeadvisor.auth.exception.DuplicateEmailException;
import com.perfumeadvisor.auth.exception.InvalidCredentialsException;
import com.perfumeadvisor.auth.service.AuthService;
import jakarta.servlet.http.Cookie;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @MockitoBean
    private AuthService authService;

    @Test
    @DisplayName("POST /api/v1/auth/register returns 201 with UserResponse and no password hash")
    void registerReturns201() throws Exception {
        UUID userId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-12-03T00:00:00Z");
        when(authService.register(any()))
                .thenReturn(new UserResponse(userId, "alice@example.com", createdAt));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "alice@example.com",
                                  "password": "strongPassword123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.createdAt").value(createdAt.toString()))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register returns 400 ProblemDetail on invalid email or short password")
    void registerReturns400OnValidationError() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "not-an-email",
                                  "password": "short"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register returns 400 ProblemDetail when password exceeds 72 characters")
    void registerReturns400WhenPasswordTooLong() throws Exception {
        String tooLongPassword = "a".repeat(73);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "alice@example.com",
                                  "password": "%s"
                                }
                                """.formatted(tooLongPassword)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    @DisplayName("POST /api/v1/auth/register returns 409 ProblemDetail on duplicate email")
    void registerReturns409OnDuplicateEmail() throws Exception {
        when(authService.register(any()))
                .thenThrow(new DuplicateEmailException("An account with this email already exists"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "alice@example.com",
                                  "password": "strongPassword123"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Duplicate Email"))
                .andExpect(jsonPath("$.detail").value("An account with this email already exists"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login returns 200 with HttpOnly cookie and UserResponse")
    void loginReturns200AndSetsCookie() throws Exception {
        UUID userId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-12-03T00:00:00Z");
        when(authService.login(any()))
                .thenReturn(new AuthService.LoginResult(
                        new UserResponse(userId, "alice@example.com", createdAt),
                        "mock.jwt.token"
                ));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "alice@example.com",
                                  "password": "strongPassword123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE,
                        Matchers.allOf(
                                Matchers.containsString("access_token=mock.jwt.token"),
                                Matchers.containsString("HttpOnly"),
                                Matchers.containsString("SameSite=Lax"),
                                Matchers.containsString("Path=/")
                        )))
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login returns 401 ProblemDetail on invalid credentials")
    void loginReturns401OnInvalidCredentials() throws Exception {
        when(authService.login(any())).thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "alice@example.com",
                                  "password": "wrongPassword123"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Invalid email or password"));
    }

    @Test
    @DisplayName("GET /api/v1/auth/me without cookie returns 401 ProblemDetail JSON")
    void meWithoutCookieReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    @DisplayName("GET /api/v1/auth/me with valid JWT cookie returns 200 UserResponse")
    void meWithValidCookieReturns200() throws Exception {
        UUID userId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-12-03T00:00:00Z");
        when(authService.getCurrentUser(userId))
                .thenReturn(new UserResponse(userId, "alice@example.com", createdAt));

        String validJwt = encodeJwt(userId, Instant.now().plus(1, ChronoUnit.HOURS));

        mockMvc.perform(get("/api/v1/auth/me")
                        .cookie(new Cookie("access_token", validJwt)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    @DisplayName("GET /api/v1/auth/me with expired JWT cookie returns 401 ProblemDetail JSON")
    void meWithExpiredTokenReturns401() throws Exception {
        UUID userId = UUID.randomUUID();
        String expiredJwt = encodeJwt(userId, Instant.now().minus(1, ChronoUnit.HOURS));

        mockMvc.perform(get("/api/v1/auth/me")
                        .cookie(new Cookie("access_token", expiredJwt)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("GET /api/v1/auth/me with tampered JWT cookie returns 401 ProblemDetail JSON")
    void meWithTamperedTokenReturns401() throws Exception {
        UUID userId = UUID.randomUUID();
        String validJwt = encodeJwt(userId, Instant.now().plus(1, ChronoUnit.HOURS));
        String tamperedJwt = validJwt.substring(0, validJwt.length() - 4) + "xxxx";

        mockMvc.perform(get("/api/v1/auth/me")
                        .cookie(new Cookie("access_token", tamperedJwt)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("POST /api/v1/auth/logout requires CSRF token and clears access_token cookie")
    void logoutClearsCookieWithCsrf() throws Exception {
        UUID userId = UUID.randomUUID();
        String validJwt = encodeJwt(userId, Instant.now().plus(1, ChronoUnit.HOURS));

        // Without CSRF token -> 403 Forbidden
        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(new Cookie("access_token", validJwt)))
                .andExpect(status().isForbidden());

        // With matching XSRF-TOKEN cookie and X-XSRF-TOKEN header -> 204 and Max-Age=0
        String xsrfToken = "test-csrf-token";
        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(new Cookie("access_token", validJwt))
                        .cookie(new Cookie("XSRF-TOKEN", xsrfToken))
                        .header("X-XSRF-TOKEN", xsrfToken))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE,
                        Matchers.allOf(
                                Matchers.containsString("access_token="),
                                Matchers.containsString("Max-Age=0")
                        )));
    }

    private String encodeJwt(UUID userId, Instant expiresAt) {
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(userId.toString())
                .claim("email", "alice@example.com")
                .issuedAt(expiresAt.minus(24, ChronoUnit.HOURS))
                .expiresAt(expiresAt)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
