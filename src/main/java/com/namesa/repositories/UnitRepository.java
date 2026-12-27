package com.namesa.repositories;

import com.namesa.domain.organization.unit.Unit;
import java.util.Optional;
import java.util.UUID;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnitRepository extends JpaRepository<Unit, UUID> {
    Optional<Unit> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdNot(String cnpj, UUID id);

    boolean existsByGroupId(UUID groupId);

    List<Unit> findAllByGroupId(UUID groupId);
}
