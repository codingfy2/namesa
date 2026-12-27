package com.namesa.services;

import com.namesa.domain.access.user.AccountStatus;
import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.User;
import com.namesa.repositories.UserRepository;
import java.util.UUID;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class OrganizationAccess {
    private final UserRepository users;

    public OrganizationAccess(UserRepository users) {
        this.users = users;
    }

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UUID id)) {
            throw new AccessDeniedException("Acesso não autorizado");
        }
        return users.findById(id)
            .filter(user -> user.getStatus() == AccountStatus.ACTIVE)
            .orElseThrow(() -> new AccessDeniedException("Acesso não autorizado"));
    }

    public void requireAdmin() {
        if (currentUser().getAccessProfile() != AccessProfile.ADMIN) {
            throw new AccessDeniedException("Apenas ADMIN pode alterar grupos e unidades");
        }
    }
}
