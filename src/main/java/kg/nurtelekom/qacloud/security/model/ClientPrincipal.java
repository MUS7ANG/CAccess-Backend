package kg.nurtelekom.qacloud.security.model;

import kg.nurtelekom.qacloud.enums.Role;

public interface ClientPrincipal {
    Long clientId();
    String clientSystemId();
    Role role();
}
