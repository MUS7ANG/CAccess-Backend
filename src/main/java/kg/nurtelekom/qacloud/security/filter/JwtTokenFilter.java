package kg.nurtelekom.qacloud.security.filter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kg.nurtelekom.qacloud.enums.Role;
import kg.nurtelekom.qacloud.enums.UserStatus;
import kg.nurtelekom.qacloud.security.JwtService;
import kg.nurtelekom.qacloud.security.model.UserJwtPrincipal;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtTokenFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authorizationHeader = request.getHeader("Authorization");

        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String jwtToken = authorizationHeader.substring(7);

            jwtService.validateAccessToken(jwtToken);

            Long userId = jwtService.extractUserId(jwtToken);
            Long clientId = jwtService.extractClientId(jwtToken);
            String clientSystemId = jwtService.extractClientSystemId(jwtToken);
            Role role = jwtService.extractRole(jwtToken);

            String username = jwtService.extractSubject(jwtToken);

            if (username != null
                    && SecurityContextHolder.getContext().getAuthentication() == null) {

                Authentication authentication = getAuthentication(userId, clientId, clientSystemId, role);

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

        } catch (JwtException ex) {
            SecurityContextHolder.clearContext();
            throw new BadCredentialsException("Не верный JWT токен", ex);
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        return request.getRequestURI().startsWith("/api/v1/auth/");
    }


    private static Authentication getAuthentication(Long userId, Long clientId, String clientSystemId, Role role) {

        UserJwtPrincipal principal = UserJwtPrincipal.builder()
                .userId(userId)
                .clientId(clientId)
                .clientSystemId(clientSystemId)
                .status(UserStatus.ACTIVE)
                .role(role)
                .build();

        return new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority(role.name()))
        );
    }

}