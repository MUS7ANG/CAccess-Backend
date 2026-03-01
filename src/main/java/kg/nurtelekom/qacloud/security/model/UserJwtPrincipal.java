package kg.nurtelekom.qacloud.security.model;

import kg.nurtelekom.qacloud.enums.Role;
import kg.nurtelekom.qacloud.enums.UserStatus;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserJwtPrincipal implements UserDetails, ClientPrincipal {
    private final Long userId;
    private final Long clientId;
    private final String clientSystemId;

    private final String username;
    private final String password;
    private Role role;

    private final UserStatus status;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority(Role.ADMIN.name()));
    }

    @Override
    public Long clientId() {
        return this.clientId;
    }

    @Override
    public String clientSystemId() {
        return this.clientSystemId;
    }

    @Override
    public Role role() {
        return this.role;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return this.username;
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

        return this.status == UserStatus.ACTIVE;
    }
}
