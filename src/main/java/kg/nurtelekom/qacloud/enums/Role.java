package kg.nurtelekom.qacloud.enums;

import org.springframework.security.core.GrantedAuthority;

public enum Role implements GrantedAuthority {
    SUPER_ADMIN, ADMIN, USER, API;

    @Override
    public String getAuthority() {
        return this.name();
    }
}
