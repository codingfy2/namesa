package com.namesa.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.inOrder;

import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.AccountStatus;
import com.namesa.domain.access.user.User;
import com.namesa.domain.access.user.dto.UserRequest;
import com.namesa.repositories.UserSessionRepository;
import com.namesa.repositories.UserUnitRoleRepository;
import com.namesa.repositories.GroupRepository;
import com.namesa.repositories.UnitRepository;
import com.namesa.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceTest {
    private final UserRepository repository = mock(UserRepository.class);
    private final UserSessionRepository sessions = mock(UserSessionRepository.class);
    private final UserUnitRoleRepository roles = mock(UserUnitRoleRepository.class);
    private final GroupRepository groups = mock(GroupRepository.class);
    private final UnitRepository units = mock(UnitRepository.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService(repository, sessions, roles, groups, units, encoder);
    }

    @Test
    void createHashesPasswordAndPersistsStatusAndProfile() {
        UUID unitId = UUID.randomUUID();
        when(units.existsById(unitId)).thenReturn(true);
        when(repository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(UUID.randomUUID());
            return user;
        });

        var response = service.create(new UserRequest("  PERSON@Example.COM  ", "secret123",
            "  Pessoa  ", AccountStatus.ACTIVE, AccessProfile.EMPLOYEE, null, unitId));

        var saved = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(repository).save(saved.capture());
        assertEquals("person@example.com", response.email());
        assertEquals("Pessoa", response.name());
        assertEquals(AccountStatus.ACTIVE, response.status());
        assertEquals(AccessProfile.EMPLOYEE, response.accessProfile());
        assertEquals(unitId, response.unitId());
        assertTrue(encoder.matches("secret123", saved.getValue().getPasswordHash()));
    }

    @Test
    void updateWithoutPasswordKeepsExistingHash() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setId(id);
        user.setPasswordHash(encoder.encode("old-password"));
        when(repository.findById(id)).thenReturn(Optional.of(user));
        when(repository.save(user)).thenReturn(user);

        var response = service.update(id, new UserRequest("new@example.com", null,
            "Novo nome", AccountStatus.INACTIVE, AccessProfile.ADMIN, null, null));

        assertTrue(encoder.matches("old-password", user.getPasswordHash()));
        assertEquals(AccountStatus.INACTIVE, response.status());
        assertEquals(AccessProfile.ADMIN, response.accessProfile());
    }

    @Test
    void deleteMissingUserFailsWithoutDeletingAnything() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.delete(id));
        verify(repository, never()).delete(any(User.class));
    }

    @Test
    void deleteRemovesDependentSessionsAndRolesFirst() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setId(id);
        when(repository.findById(id)).thenReturn(Optional.of(user));

        service.delete(id);

        var order = inOrder(sessions, roles, repository);
        order.verify(sessions).deleteAllByUserId(id);
        order.verify(roles).deleteAllByUserId(id);
        order.verify(repository).delete(user);
    }

    @Test
    void ownerRequiresExistingGroup() {
        UUID groupId = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class,
            () -> service.create(new UserRequest("owner@example.com", "secret123", "Owner",
                AccountStatus.ACTIVE, AccessProfile.OWNER, groupId, null)));
        verify(repository, never()).save(any(User.class));
    }

    @Test
    void employeeRequiresUnit() {
        assertThrows(IllegalArgumentException.class,
            () -> service.create(new UserRequest("employee@example.com", "secret123", "Employee",
                AccountStatus.ACTIVE, AccessProfile.EMPLOYEE, null, null)));
        verify(repository, never()).save(any(User.class));
    }
}
