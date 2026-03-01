package kg.nurtelekom.qacloud.security;

import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.User;
import kg.nurtelekom.qacloud.security.model.UserJwtPrincipal;
import kg.nurtelekom.qacloud.service.ClientService;
import kg.nurtelekom.qacloud.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtUserDetailsService implements UserDetailsService {
    private final ClientService clientService;
    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) {

        User user = userService.getByUsername(username);
        Long clientId = user.getClientId();

        Client client = clientService.getClientEntityById(clientId);

        return UserJwtPrincipal.builder()
                .userId(user.getId())
                .clientId(clientId)
                .clientSystemId(client.getClientSystemId())
                .password(user.getPassword())
                .username(username)
                .status(user.getStatus())
                .role(user.getRole())
                .build();
    }
}
