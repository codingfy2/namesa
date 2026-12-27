package com.namesa.repositories;

import com.namesa.domain.organization.group.Group;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupRepository extends JpaRepository<Group, UUID> {
    Optional<Group> findFirstByName(String name);
}
