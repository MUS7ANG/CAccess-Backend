package kg.nurtelekom.qacloud.security;

import kg.nurtelekom.qacloud.enums.Role;
import kg.nurtelekom.qacloud.security.model.ClientPrincipal;
import kg.nurtelekom.qacloud.security.model.UserJwtPrincipal;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationResolver {

    public Long getClientId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserJwtPrincipal userPrincipal) {
            return userPrincipal.getClientId();
        }
        return principal().clientId();
    }

    public String getClientSystemId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserJwtPrincipal userPrincipal) {
            return userPrincipal.getClientSystemId();
        }
        return principal().clientSystemId();
    }

    public Role getRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserJwtPrincipal userPrincipal) {
            return userPrincipal.getRole();
        }
        return principal().role();
    }

    public Long getUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserJwtPrincipal userPrincipal) {
            return userPrincipal.getUserId();
        }
        return null;
    }

    public String getUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserJwtPrincipal userPrincipal) {
            return userPrincipal.getUsername();
        }
        return "api_user";
    }

    private ClientPrincipal principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || auth.getPrincipal() == null) {
            throw new AuthenticationCredentialsNotFoundException("Аутентификация отсутствует");
        }

        if (auth.getPrincipal() instanceof ClientPrincipal clientPrincipal) {
            return clientPrincipal;
        }
        
        throw new IllegalStateException(
                "Expected ClientPrincipal but got: " + auth.getPrincipal().getClass().getSimpleName()
        );
    }
}