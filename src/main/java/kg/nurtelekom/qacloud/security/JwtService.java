package kg.nurtelekom.qacloud.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import kg.nurtelekom.qacloud.config.JwtProperties;
import kg.nurtelekom.qacloud.enums.Role;
import kg.nurtelekom.qacloud.security.model.UserJwtPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class JwtService {
    private final JwtProperties jwtProperties;
    private Key key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes());
    }

    public String generateAccessToken(UserJwtPrincipal userJwtPrincipal) {
        return buildToken(userJwtPrincipal, jwtProperties.getAccess(), "ACCESS");
    }

    public String generateRefreshToken(UserJwtPrincipal userJwtPrincipal) {

        return buildToken(userJwtPrincipal, jwtProperties.getRefresh(), "REFRESH");
    }

    public Long extractUserId(String token) {

        return extractClaim(token, claims -> claims.get("userId", Long.class));
    }

    public Long extractClientId(String token) {

        return extractClaim(token, claims -> claims.get("clientId", Long.class));
    }

    public String extractClientSystemId(String token) {

        return extractClaim(token, claims -> claims.get("clientSystemId", String.class));
    }

    public Role extractRole(String token) {

        return Role.valueOf(extractClaim(token, claims -> claims.get("role", String.class)));
    }


    public String extractSubject(String token) {

        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {

        final Claims claims = extractAllClaims(token);

        return claimsResolver.apply(claims);
    }

    public Claims extractAllClaims(String token) {

        return Jwts
                .parser()
                .verifyWith((SecretKey) key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Claims extractAllClaimsAllowExpired(String token) {
        try {
            return Jwts
                    .parser()
                    .verifyWith((SecretKey) key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            return e.getClaims();
        }
    }


    private String buildToken(
            UserJwtPrincipal jwtPrincipal,
            Long expiration,
            String type
    ) {
        return Jwts.builder()
                .subject(jwtPrincipal.getUsername()) // идентификатор пользователя
                .claim("userId", jwtPrincipal.getUserId())
                .claim("clientId", jwtPrincipal.getClientId())
                .claim("clientSystemId", jwtPrincipal.getClientSystemId())
                .claim("role", jwtPrincipal.role())
                .claim("type", type)
                .issuedAt(new Date())
                .expiration(Date.from(
                        Instant.now().plus(expiration, ChronoUnit.DAYS)
                ))
                .signWith(key)
                .compact();
    }

    public String generateAccessTokenForClient(Long clientId, String clientSystemId) {

        return Jwts.builder()
                .subject(clientSystemId)
                .claim("clientId", clientId)
                .claim("clientSystemId", clientSystemId)
                .claim("role", Role.API)
                .claim("type", "ACCESS")
                .issuedAt(new Date())
                .expiration(Date.from(
                        Instant.now().plus(jwtProperties.getAccess(), ChronoUnit.DAYS)
                ))
                .signWith(key)
                .compact();
    }

    public void validateAccessToken(String token) {
        Claims claims = extractAllClaims(token);

        if (!"ACCESS".equals(claims.get("type", String.class))) {
            throw new JwtException("Не верный тип токена");
        }

        if (claims.getExpiration().before(new Date())) {
            throw new JwtException("Истек срок действия токена");
        }
    }
}
