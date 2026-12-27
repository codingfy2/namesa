package com.namesa.config;

import com.namesa.domain.access.user.AccessProfile;
import com.namesa.domain.access.user.AccountStatus;
import com.namesa.domain.access.user.User;
import com.namesa.domain.organization.group.Group;
import com.namesa.domain.organization.unit.Unit;
import com.namesa.repositories.GroupRepository;
import com.namesa.repositories.UnitRepository;
import com.namesa.repositories.UserRepository;
import java.util.UUID;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates repeatable sample accounts and restaurants only in the dev profile. */
@Component
@Profile("dev")
public class DemoDataSeeder implements ApplicationRunner {
    private final GroupRepository groups;
    private final UnitRepository units;
    private final UserRepository users;
    private final PasswordEncoder passwords;

    public DemoDataSeeder(GroupRepository groups, UnitRepository units, UserRepository users,
        PasswordEncoder passwords) {
        this.groups = groups;
        this.units = units;
        this.users = users;
        this.passwords = passwords;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Group example = createGroup("Grupo Restaurante Exemplo");
        Unit exampleCenter = createUnit(example, "restaurante-demo", "Restaurante Demo Centro", "12345678000195");

        Group mountain = createGroup("Grupo Sabor da Serra");
        Unit mountainCenter = createUnit(mountain, "sabor-serra-centro", "Sabor da Serra Centro", "98765432000198");
        Unit mountainNorth = createUnit(mountain, "sabor-serra-norte", "Sabor da Serra Norte", "98765432000279");

        Group harbor = createGroup("Bistrô do Porto");
        Unit harborCenter = createUnit(harbor, "bistro-porto", "Bistrô do Porto", "31415926000171");

        createUser("admin.demo@namesa.local", "Admin Demo", AccessProfile.ADMIN, null, null);
        createUser("owner.demo@namesa.local", "Owner Demo", AccessProfile.OWNER, example.getId(), null);
        createUser("employee.demo@namesa.local", "Employee Demo", AccessProfile.EMPLOYEE, null, exampleCenter.getId());
        createUser("owner.serra@namesa.local", "Owner Serra", AccessProfile.OWNER, mountain.getId(), null);
        createUser("employee.serra.centro@namesa.local", "Employee Serra Centro", AccessProfile.EMPLOYEE,
            null, mountainCenter.getId());
        createUser("employee.serra.norte@namesa.local", "Employee Serra Norte", AccessProfile.EMPLOYEE,
            null, mountainNorth.getId());
        createUser("owner.porto@namesa.local", "Owner Porto", AccessProfile.OWNER, harbor.getId(), null);
        createUser("employee.porto@namesa.local", "Employee Porto", AccessProfile.EMPLOYEE,
            null, harborCenter.getId());
    }

    private Group createGroup(String name) {
        return groups.findFirstByName(name).orElseGet(() -> {
            Group created = new Group();
            created.setName(name);
            created.setActive(true);
            return groups.save(created);
        });
    }

    private Unit createUnit(Group group, String slug, String name, String cnpj) {
        Unit unit = units.findBySlug(slug).orElseGet(() -> {
            Unit created = new Unit();
            created.setGroupId(group.getId());
            created.setSlug(slug);
            created.setName(name);
            created.setCnpj(cnpj);
            created.setTimezone("America/Sao_Paulo");
            created.setActive(true);
            return units.save(created);
        });
        if (unit.getCnpj() == null) {
            unit.setCnpj(cnpj);
            units.save(unit);
        }
        return unit;
    }

    private void createUser(String email, String name, AccessProfile profile, UUID groupId, UUID unitId) {
        if (users.existsByEmailIgnoreCase(email)) {
            return;
        }
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwords.encode("Teste@123"));
        user.setName(name);
        user.setStatus(AccountStatus.ACTIVE);
        user.setAccessProfile(profile);
        user.setGroupId(groupId);
        user.setUnitId(unitId);
        users.save(user);
    }
}
