package com.namesa.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.User;
import com.namesa.domain.organization.group.Group;
import com.namesa.domain.organization.unit.Unit;
import com.namesa.domain.organization.unit.dto.UnitRequest;
import com.namesa.repositories.GroupRepository;
import com.namesa.repositories.UnitRepository;
import com.namesa.repositories.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

class OrganizationServicesTest {
    private final GroupRepository groups = mock(GroupRepository.class);
    private final UnitRepository units = mock(UnitRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final OrganizationAccess access = mock(OrganizationAccess.class);
    private final GroupService groupService = new GroupService(groups, units, users, access);
    private final UnitService unitService = new UnitService(units, groups, users, access);

    @Test
    void ownerSeesOnlyOwnGroup() {
        UUID ownGroupId = UUID.randomUUID();
        UUID otherGroupId = UUID.randomUUID();
        User owner = actor(AccessProfile.OWNER, ownGroupId, null);
        Group ownGroup = group(ownGroupId);
        Group otherGroup = group(otherGroupId);
        when(access.currentUser()).thenReturn(owner);
        when(groups.findById(ownGroupId)).thenReturn(Optional.of(ownGroup));
        when(groups.findById(otherGroupId)).thenReturn(Optional.of(otherGroup));

        assertEquals(List.of(ownGroupId), groupService.list().stream().map(response -> response.id()).toList());
        assertThrows(AccessDeniedException.class, () -> groupService.get(otherGroupId));
    }

    @Test
    void employeeSeesOnlyAssignedUnit() {
        UUID unitId = UUID.randomUUID();
        Unit ownUnit = unit(unitId, UUID.randomUUID());
        Unit otherUnit = unit(UUID.randomUUID(), UUID.randomUUID());
        when(access.currentUser()).thenReturn(actor(AccessProfile.EMPLOYEE, null, unitId));
        when(units.findById(unitId)).thenReturn(Optional.of(ownUnit));
        when(units.findById(otherUnit.getId())).thenReturn(Optional.of(otherUnit));

        assertEquals(List.of(unitId), unitService.list().stream().map(response -> response.id()).toList());
        assertThrows(AccessDeniedException.class, () -> unitService.get(otherUnit.getId()));
    }

    @Test
    void ownerSeesUnitsOnlyWithinOwnGroup() {
        UUID groupId = UUID.randomUUID();
        Unit ownUnit = unit(UUID.randomUUID(), groupId);
        Unit otherUnit = unit(UUID.randomUUID(), UUID.randomUUID());
        when(access.currentUser()).thenReturn(actor(AccessProfile.OWNER, groupId, null));
        when(units.findAllByGroupId(groupId)).thenReturn(List.of(ownUnit));
        when(units.findById(otherUnit.getId())).thenReturn(Optional.of(otherUnit));

        assertEquals(List.of(ownUnit.getId()), unitService.list().stream().map(response -> response.id()).toList());
        assertThrows(AccessDeniedException.class, () -> unitService.get(otherUnit.getId()));
    }

    @Test
    void adminCreatesUnitWithNormalizedCnpj() {
        UUID groupId = UUID.randomUUID();
        when(groups.existsById(groupId)).thenReturn(true);
        when(units.save(any(Unit.class))).thenAnswer(invocation -> {
            Unit value = invocation.getArgument(0);
            value.setId(UUID.randomUUID());
            return value;
        });

        var result = unitService.create(new UnitRequest(groupId, "  loja-centro ", "Loja Centro",
            "12.345.678/0001-95", "America/Sao_Paulo", true));

        assertEquals("12345678000195", result.cnpj());
        assertEquals(groupId, result.groupId());
    }

    private static User actor(AccessProfile profile, UUID groupId, UUID unitId) {
        User user = new User();
        user.setAccessProfile(profile);
        user.setGroupId(groupId);
        user.setUnitId(unitId);
        return user;
    }

    private static Group group(UUID id) {
        Group group = new Group();
        group.setId(id);
        return group;
    }

    private static Unit unit(UUID id, UUID groupId) {
        Unit unit = new Unit();
        unit.setId(id);
        unit.setGroupId(groupId);
        return unit;
    }
}
