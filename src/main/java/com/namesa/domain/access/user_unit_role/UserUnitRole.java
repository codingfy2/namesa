package com.namesa.domain.access.user_unit_role;

import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Função que um usuário exerce em uma unidade, como atendente ou operador de caixa. */
@Entity
@Table(name = "user_unit_roles")
@Getter
@Setter
@NoArgsConstructor
public class UserUnitRole {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "role")
    private String role;

    @Column(name = "active")
    private Boolean active;

    @Version
    private Long version;
}
