package com.namesa.services;

import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.User;
import com.namesa.domain.organization.group.Group;
import com.namesa.domain.organization.group.dto.GroupRequest;
import com.namesa.domain.organization.group.dto.GroupResponse;
import com.namesa.domain.organization.group.dto.GroupOwnerResponse;
import com.namesa.repositories.GroupRepository;
import com.namesa.repositories.UnitRepository;
import com.namesa.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroupService {
    private final GroupRepository groups;
    private final UnitRepository units;
    private final UserRepository users;
    private final OrganizationAccess access;

    public GroupService(GroupRepository groups, UnitRepository units, UserRepository users,
        OrganizationAccess access) {
        this.groups = groups;
        this.units = units;
        this.users = users;
        this.access = access;
    }

    @Transactional
    public GroupResponse create(GroupRequest request) {
        access.requireAdmin();
        Group group = new Group();
        apply(group, request);
        return toResponse(groups.save(group));
    }

    @Transactional(readOnly = true)
    public GroupResponse get(UUID id) {
        Group group = find(id);
        ensureCanRead(access.currentUser(), id);
        return toResponse(group);
    }

    @Transactional(readOnly = true)
    public List<GroupResponse> list() {
        User actor = access.currentUser();
        if (actor.getAccessProfile() == AccessProfile.ADMIN) {
            return groups.findAll().stream().map(GroupService::toResponse).toList();
        }
        if (actor.getAccessProfile() == AccessProfile.OWNER && actor.getGroupId() != null) {
            return groups.findById(actor.getGroupId()).stream().map(GroupService::toResponse).toList();
        }
        throw new AccessDeniedException("Perfil sem acesso a grupos");
    }

    @Transactional(readOnly = true)
    public List<GroupOwnerResponse> owners(UUID id) {
        access.requireAdmin();
        find(id);
        return users.findAllByGroupIdAndAccessProfile(id, AccessProfile.OWNER).stream()
            .map(owner -> new GroupOwnerResponse(owner.getId(), owner.getName(), owner.getEmail(), owner.getStatus()))
            .toList();
    }

    @Transactional
    public GroupResponse update(UUID id, GroupRequest request) {
        access.requireAdmin();
        Group group = find(id);
        apply(group, request);
        return toResponse(groups.save(group));
    }

    @Transactional
    public void delete(UUID id) {
        access.requireAdmin();
        Group group = find(id);
        if (units.existsByGroupId(id) || users.existsByGroupId(id)) {
            throw new ResourceConflictException("Grupo possui unidades ou usuários vinculados");
        }
        groups.delete(group);
    }

    private void ensureCanRead(User actor, UUID id) {
        if (actor.getAccessProfile() == AccessProfile.ADMIN) {
            return;
        }
        if (actor.getAccessProfile() != AccessProfile.OWNER || !id.equals(actor.getGroupId())) {
            throw new AccessDeniedException("Grupo fora do seu acesso");
        }
    }

    private Group find(UUID id) {
        return groups.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Grupo não encontrado: " + id));
    }

    private static void apply(Group group, GroupRequest request) {
        if (request == null || request.name() == null || request.name().isBlank() || request.active() == null) {
            throw new IllegalArgumentException("Nome e status do grupo são obrigatórios");
        }
        group.setName(request.name().trim());
        group.setActive(request.active());
    }

    private static GroupResponse toResponse(Group group) {
        return new GroupResponse(group.getId(), group.getName(), group.getActive(), group.getVersion());
    }
}
