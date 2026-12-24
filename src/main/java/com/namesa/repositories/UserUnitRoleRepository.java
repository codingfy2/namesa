package com.namesa.repositories;

import com.namesa.domain.access.user_unit_role.UserUnitRole;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserUnitRoleRepository extends JpaRepository<UserUnitRole, UUID> {
    void deleteAllByUserId(UUID userId);
}
