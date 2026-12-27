package com.namesa.services;

import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.User;
import com.namesa.domain.organization.unit.Unit;
import com.namesa.domain.organization.unit.dto.UnitRequest;
import com.namesa.domain.organization.unit.dto.UnitResponse;
import com.namesa.domain.organization.unit.dto.UnitEmployeeResponse;
import com.namesa.repositories.GroupRepository;
import com.namesa.repositories.UnitRepository;
import com.namesa.repositories.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UnitService {
    private final UnitRepository units;
    private final GroupRepository groups;
    private final UserRepository users;
    private final OrganizationAccess access;

    public UnitService(UnitRepository units, GroupRepository groups, UserRepository users,
        OrganizationAccess access) {
        this.units = units;
        this.groups = groups;
        this.users = users;
        this.access = access;
    }

    @Transactional
    public UnitResponse create(UnitRequest request) {
        access.requireAdmin();
        Unit unit = new Unit();
        apply(unit, request);
        return toResponse(units.save(unit));
    }

    @Transactional(readOnly = true)
    public UnitResponse get(UUID id) {
        Unit unit = find(id);
        ensureCanRead(access.currentUser(), unit);
        return toResponse(unit);
    }

    @Transactional(readOnly = true)
    public List<UnitResponse> list() {
        User actor = access.currentUser();
        List<Unit> visible = switch (actor.getAccessProfile()) {
            case ADMIN -> units.findAll();
            case OWNER -> actor.getGroupId() == null ? List.of() : units.findAllByGroupId(actor.getGroupId());
            case EMPLOYEE -> actor.getUnitId() == null ? List.of() : units.findById(actor.getUnitId()).stream().toList();
        };
        return visible.stream().map(UnitService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<UnitEmployeeResponse> employees(UUID id) {
        access.requireAdmin();
        find(id);
        return users.findAllByUnitIdAndAccessProfile(id, AccessProfile.EMPLOYEE).stream()
            .map(user -> new UnitEmployeeResponse(user.getId(), user.getName(), user.getEmail(), user.getStatus()))
            .toList();
    }

    @Transactional
    public UnitResponse update(UUID id, UnitRequest request) {
        access.requireAdmin();
        Unit unit = find(id);
        apply(unit, request);
        return toResponse(units.save(unit));
    }

    @Transactional
    public void delete(UUID id) {
        access.requireAdmin();
        Unit unit = find(id);
        if (users.existsByUnitId(id)) {
            throw new ResourceConflictException("Unidade possui usuários vinculados");
        }
        units.delete(unit);
    }

    private void ensureCanRead(User actor, Unit unit) {
        boolean allowed = switch (actor.getAccessProfile()) {
            case ADMIN -> true;
            case OWNER -> unit.getGroupId() != null && unit.getGroupId().equals(actor.getGroupId());
            case EMPLOYEE -> unit.getId().equals(actor.getUnitId());
        };
        if (!allowed) {
            throw new AccessDeniedException("Unidade fora do seu acesso");
        }
    }

    private Unit find(UUID id) {
        return units.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Unidade não encontrada: " + id));
    }

    private void apply(Unit unit, UnitRequest request) {
        if (request == null || request.groupId() == null || !groups.existsById(request.groupId())) {
            throw new IllegalArgumentException("Grupo da unidade é obrigatório e deve existir");
        }
        String slug = required(request.slug(), "Slug").toLowerCase(Locale.ROOT);
        if (!slug.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw new IllegalArgumentException("Slug inválido");
        }
        String cnpj = normalizeCnpj(request.cnpj());
        String timezone = required(request.timezone(), "Fuso horário");
        try {
            ZoneId.of(timezone);
        } catch (DateTimeException error) {
            throw new IllegalArgumentException("Fuso horário inválido");
        }
        if (request.active() == null) {
            throw new IllegalArgumentException("Status da unidade é obrigatório");
        }
        if (units.findBySlug(slug).filter(existing -> !existing.getId().equals(unit.getId())).isPresent()) {
            throw new IllegalArgumentException("Slug já cadastrado");
        }
        if (unit.getId() == null ? units.existsByCnpj(cnpj) : units.existsByCnpjAndIdNot(cnpj, unit.getId())) {
            throw new IllegalArgumentException("CNPJ já cadastrado");
        }
        unit.setGroupId(request.groupId());
        unit.setSlug(slug);
        unit.setName(required(request.name(), "Nome"));
        unit.setCnpj(cnpj);
        unit.setTimezone(timezone);
        unit.setActive(request.active());
    }

    private static String normalizeCnpj(String value) {
        String cnpj = required(value, "CNPJ").toUpperCase(Locale.ROOT).replaceAll("[./-]", "");
        if (!cnpj.matches("[A-Z0-9]{12}[0-9]{2}")) {
            throw new IllegalArgumentException("CNPJ deve ter 14 posições, com dois dígitos finais numéricos");
        }
        return cnpj;
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " é obrigatório");
        }
        return value.trim();
    }

    private static UnitResponse toResponse(Unit unit) {
        return new UnitResponse(unit.getId(), unit.getGroupId(), unit.getSlug(), unit.getName(),
            unit.getCnpj(), unit.getTimezone(), unit.getActive(), unit.getVersion());
    }
}
