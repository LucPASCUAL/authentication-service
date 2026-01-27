package com.lpa.authentication_service.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.lpa.authentication_service.model.constants.EntityColumn;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
public class Privilege {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = EntityColumn.Privilege.NAME, nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = EntityColumn.Privilege.DESCRIPTION, nullable = true, length = 500)
    private String description;

    @ManyToMany(mappedBy = "privileges")
    @JsonIgnore //ignore this field during deserialization to avoid infinite loops
    private Set<Role> roles = new HashSet<>();

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdDate;

    @UpdateTimestamp
    @Column(name = "updated_at")
    @Setter(AccessLevel.NONE)
    private LocalDateTime updatedDate;

    @Builder
    public Privilege(String name) {
        this.name = name;
    }

    public void addRole(Role role) {
        if (role == null)
            return;
        role.addPrivilege(this);
    }

    public void removeRole(Role role) {
        if (role == null)
            return;
        role.removePrivilege(this);
    }
}
