package kg.nurtelekom.qacloud.security.model;

import kg.nurtelekom.qacloud.enums.Role;

public record ApiKeyPrincipal(Long clientId, String clientSystemId) implements ClientPrincipal {

    @Override
    public Role role() {
        return Role.API;
    }
}

