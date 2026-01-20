package com.lpa.authentication_service.model.entity;

import com.lpa.authentication_service.model.constants.EntityColumn;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "user_auth")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = EntityColumn.User.USERNAME, unique = true, nullable = false, length = 50)
    private String username;

    @Column(name = EntityColumn.User.PASSWORD, nullable = false)
    private String password;

    @ManyToMany(fetch = FetchType.EAGER) //the roles are loaded directly
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    @Column(nullable = false)
    private boolean isEnable;

    @CreationTimestamp
    @Column(name = EntityColumn.Common.CREATED_AT, updatable = false)
    @Setter(AccessLevel.NONE)
    private LocalDate createdDate;

    @UpdateTimestamp
    @Column(name = EntityColumn.Common.UPDATED_AT)
    @Setter(AccessLevel.NONE)
    private LocalDate updatedDate;

    @Builder
    public User(String username, String password, boolean isEnable, Set<Role> roles) {
        this.username = username;
        this.password = password;
        this.isEnable = isEnable;
        if (roles != null)
            this.roles = roles;
    }

    /**
      * Returns the user's role(s).
      * By convention, any authority whose name starts with "ROLE_" is treated by Spring Security as a role,
      * while other authorities are considered fine-grained permissions.
      *
      * @return a collection of user's role(s)
      */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.addAll(
                roles.stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                        .collect(Collectors.toSet())
        );
        authorities.addAll(
                roles.stream()
                        .flatMap(role -> role.getPrivileges().stream())
                        .map(privilege -> new SimpleGrantedAuthority(privilege.getName()))
                        .collect(Collectors.toSet())
        );
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return isEnable;
    }
}
