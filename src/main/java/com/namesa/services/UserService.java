package com.namesa.services;

import com.namesa.domain.access.user.User;
import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.dto.UserRequest;
import com.namesa.domain.access.user.dto.UserResponse;
import com.namesa.repositories.UserRepository;
import com.namesa.repositories.UserSessionRepository;
import com.namesa.repositories.UserUnitRoleRepository;
import com.namesa.repositories.GroupRepository;
import com.namesa.repositories.UnitRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository repository;
    private final UserSessionRepository sessions;
    private final UserUnitRoleRepository roles;
    private final GroupRepository groups;
    private final UnitRepository units;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, UserSessionRepository sessions,
        UserUnitRoleRepository roles, GroupRepository groups, UnitRepository units,
        PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.sessions = sessions;
        this.roles = roles;
        this.groups = groups;
        this.units = units;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        String email = normalizeEmail(request.email());
        requireText(request.password(), "Senha");
        String name = requireText(request.name(), "Nome");
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("E-mail já cadastrado");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setName(name);
        user.setStatus(requireValue(request.status(), "Status"));
        assignCompany(user, request);
        return toResponse(repository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Transactional
    public UserResponse update(UUID id, UserRequest request) {
        User user = find(id);
        String email = normalizeEmail(request.email());
        String name = requireText(request.name(), "Nome");
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new IllegalArgumentException("E-mail já cadastrado");
        }

        user.setEmail(email);
        user.setName(name);
        user.setStatus(requireValue(request.status(), "Status"));
        assignCompany(user, request);
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return toResponse(repository.save(user));
    }

    @Transactional
    public void delete(UUID id) {
        User user = find(id);
        sessions.deleteAllByUserId(id);
        roles.deleteAllByUserId(id);
        repository.delete(user);
    }

    private User find(UUID id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado: " + id));
    }

    private static String normalizeEmail(String email) {
        String normalized = requireText(email, "E-mail").toLowerCase(java.util.Locale.ROOT);
        if (!normalized.contains("@")) {
            throw new IllegalArgumentException("E-mail inválido");
        }
        return normalized;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " é obrigatório");
        }
        return value.trim();
    }

    private static <T> T requireValue(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " é obrigatório");
        }
        return value;
    }

    private void assignCompany(User user, UserRequest request) {
        AccessProfile profile = requireValue(request.accessProfile(), "Perfil de acesso");
        switch (profile) {
            case OWNER -> {
                UUID groupId = requireValue(request.groupId(), "Grupo do OWNER");
                if (request.unitId() != null || !groups.existsById(groupId)) {
                    throw new IllegalArgumentException("OWNER precisa de um grupo válido e não pode ter unidade");
                }
                user.setGroupId(groupId);
                user.setUnitId(null);
            }
            case EMPLOYEE -> {
                UUID unitId = requireValue(request.unitId(), "Unidade do EMPLOYEE");
                if (request.groupId() != null || !units.existsById(unitId)) {
                    throw new IllegalArgumentException("EMPLOYEE precisa de uma unidade válida e não pode ter grupo direto");
                }
                user.setGroupId(null);
                user.setUnitId(unitId);
            }
            case ADMIN -> {
                if (request.groupId() != null || request.unitId() != null) {
                    throw new IllegalArgumentException("ADMIN não deve informar grupo ou unidade");
                }
                user.setGroupId(null);
                user.setUnitId(null);
            }
        }
        user.setAccessProfile(profile);
    }

    private static UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getStatus(),
            user.getAccessProfile(), user.getGroupId(), user.getUnitId(), user.getVersion());
    }
}
