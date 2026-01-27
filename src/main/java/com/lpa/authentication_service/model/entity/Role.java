package com.lpa.authentication_service.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.lpa.authentication_service.model.constants.EntityColumn;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** Role entity <br />
  * In Spring Security, roles must begin with the prefix ROLE_ if you use hasRole().
  * If you use hasAuthority(), you can name your privileges however you want.
  *
  */
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
@ToString(exclude = "users")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = EntityColumn.Role.NAME, nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = EntityColumn.Role.DESCRIPTION, nullable = true, length = 500)
    private String description;

    @ManyToMany(mappedBy = "roles")
    @JsonIgnore //ignore this field during deserialization to avoid infinite loops
    private Set<User> users;

    @ManyToMany(fetch = FetchType.EAGER) //privileges are loaded directly
    @JoinTable(
            name = "roles_privileges",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "privilege_id")
    )
    private Set<Privilege> privileges = new HashSet<>();

    @CreatedDate
    @Column(name = EntityColumn.Common.CREATED_AT, updatable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdDate;

    @LastModifiedDate
    @Column(name = EntityColumn.Common.UPDATED_AT)
    @Setter(AccessLevel.NONE)
    private LocalDateTime updatedDate;

    @Builder
    public Role(String name, String description, Set<Privilege> privileges) {
        this.name = name;
        this.description = description;
        if (privileges != null)
            this.privileges = privileges;
    }

    public void addPrivilege(Privilege privilege) {
        if (privilege == null)
            return;
        privileges.add(privilege);
        privilege.getRoles().add(this);
    }

    public void removePrivilege(Privilege privilege) {
        if (privilege == null)
            return;
        privileges.remove(privilege);
        privilege.getRoles().remove(this);
    }
}
