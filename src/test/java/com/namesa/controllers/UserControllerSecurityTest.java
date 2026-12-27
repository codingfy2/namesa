package com.namesa.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.namesa.config.SecurityConfig;
import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.AccountStatus;
import com.namesa.domain.access.user.User;
import com.namesa.domain.access.user.dto.UserResponse;
import com.namesa.services.SessionTokenService;
import com.namesa.services.UserService;
import jakarta.servlet.http.Cookie;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({UserController.class, AuthController.class})
@Import(SecurityConfig.class)
class UserControllerSecurityTest {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    UserService users;

    @MockitoBean
    SessionTokenService tokens;

    @Test
    void anyoneCanCreateUser() throws Exception {
        UUID id = UUID.randomUUID();
        when(users.create(any())).thenReturn(new UserResponse(id, "admin@example.com", "Admin",
            AccountStatus.ACTIVE, AccessProfile.ADMIN, null, null, 0L));

        mvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"admin@example.com","password":"secret123","name":"Admin",
                     "status":"ACTIVE","accessProfile":"ADMIN"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/v1/users/" + id));
    }

    @Test
    void getRequiresAdminCookie() throws Exception {
        UUID id = UUID.randomUUID();
        mvc.perform(get("/api/v1/users/{id}", id)).andExpect(status().isUnauthorized());

        User employee = user(AccessProfile.EMPLOYEE);
        when(tokens.authenticate("employee-token")).thenReturn(Optional.of(employee));
        mvc.perform(get("/api/v1/users/{id}", id)
                .cookie(new Cookie(SessionTokenService.COOKIE_NAME, "employee-token")))
            .andExpect(status().isForbidden());

        User admin = user(AccessProfile.ADMIN);
        when(tokens.authenticate("admin-token")).thenReturn(Optional.of(admin));
        when(users.get(id)).thenReturn(new UserResponse(id, "person@example.com", "Person",
            AccountStatus.ACTIVE, AccessProfile.EMPLOYEE, null, UUID.randomUUID(), 0L));
        mvc.perform(get("/api/v1/users/{id}", id)
                .cookie(new Cookie(SessionTokenService.COOKIE_NAME, "admin-token")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void adminCanUpdateAndDeleteWithCsrfToken() throws Exception {
        UUID id = UUID.randomUUID();
        when(tokens.authenticate("admin-token")).thenReturn(Optional.of(user(AccessProfile.ADMIN)));
        when(users.update(any(), any())).thenReturn(new UserResponse(id, "person@example.com", "Person",
            AccountStatus.ACTIVE, AccessProfile.EMPLOYEE, null, UUID.randomUUID(), 1L));
        Cookie cookie = new Cookie(SessionTokenService.COOKIE_NAME, "admin-token");

        mvc.perform(put("/api/v1/users/{id}", id).cookie(cookie).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"person@example.com","name":"Person",
                     "status":"ACTIVE","accessProfile":"EMPLOYEE"}
                    """))
            .andExpect(status().isOk());
        mvc.perform(delete("/api/v1/users/{id}", id).cookie(cookie).with(csrf()))
            .andExpect(status().isNoContent());
        verify(users).delete(id);
    }

    @Test
    void loginSetsHttpOnlyCookieAndCsrfEndpointProvidesToken() throws Exception {
        when(tokens.login(any())).thenReturn("opaque-token");

        mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@example.com\",\"password\":\"secret123\"}"))
            .andExpect(status().isNoContent())
            .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("namesa_session=opaque-token")))
            .andExpect(header().string("Set-Cookie", org.hamcrest.Matchers.containsString("HttpOnly")));

        mvc.perform(get("/api/v1/auth/csrf"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void updateRequiresCsrfEvenWithAdminCookie() throws Exception {
        UUID id = UUID.randomUUID();
        when(tokens.authenticate("admin-token")).thenReturn(Optional.of(user(AccessProfile.ADMIN)));
        mvc.perform(put("/api/v1/users/{id}", id)
                .cookie(new Cookie(SessionTokenService.COOKIE_NAME, "admin-token"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isForbidden());
    }

    private static User user(AccessProfile profile) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setStatus(AccountStatus.ACTIVE);
        user.setAccessProfile(profile);
        return user;
    }
}
