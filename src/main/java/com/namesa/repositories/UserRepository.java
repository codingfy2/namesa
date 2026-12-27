package com.namesa.repositories;

import com.namesa.domain.access.user.User;
import com.namesa.domain.access.user.AccessProfile;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    boolean existsByGroupId(UUID groupId);

    List<User> findAllByGroupIdAndAccessProfile(UUID groupId, AccessProfile accessProfile);

    boolean existsByUnitId(UUID unitId);

    List<User> findAllByUnitIdAndAccessProfile(UUID unitId, AccessProfile accessProfile);
}
