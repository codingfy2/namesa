package com.namesa.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.namesa.config.SecurityConfig;
import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.AccountStatus;
import com.namesa.domain.access.user.User;
import com.namesa.domain.organization.group.dto.GroupResponse;
import com.namesa.services.GroupService;
import com.namesa.services.SessionTokenService;
import com.namesa.services.UnitService;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({GroupController.class, UnitController.class})
@Import(SecurityConfig.class)
class OrganizationControllerSecurityTest {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    GroupService groups;

    @MockitoBean
    UnitService units;

    @MockitoBean
    SessionTokenService tokens;

    @Test
    void onlyAdminCreatesGroupsAndUnits() throws Exception {
        when(tokens.authenticate("admin")).thenReturn(Optional.of(user(AccessProfile.ADMIN)));
        when(tokens.authenticate("owner")).thenReturn(Optional.of(user(AccessProfile.OWNER)));
        when(groups.create(any())).thenReturn(new GroupResponse(UUID.randomUUID(), "Grupo", true, 0L));

        mvc.perform(post("/api/v1/groups").cookie(cookie("owner")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Grupo\",\"active\":true}"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/units").cookie(cookie("owner")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/groups").cookie(cookie("admin")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Grupo\",\"active\":true}"))
            .andExpect(status().isCreated());
    }

    @Test
    void employeeCanReadUnitButNotGroup() throws Exception {
        when(tokens.authenticate("employee")).thenReturn(Optional.of(user(AccessProfile.EMPLOYEE)));

        mvc.perform(get("/api/v1/units").cookie(cookie("employee")))
            .andExpect(status().isOk());
        mvc.perform(get("/api/v1/groups").cookie(cookie("employee")))
            .andExpect(status().isForbidden());
    }

    private static Cookie cookie(String value) {
        return new Cookie(SessionTokenService.COOKIE_NAME, value);
    }

    private static User user(AccessProfile profile) {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setStatus(AccountStatus.ACTIVE);
        user.setAccessProfile(profile);
        return user;
    }
}
