package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.config.JwtProperties;
import kg.nurtelekom.qacloud.model.RefreshToken;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class RefreshTokenMapper {
    private final JwtProperties jwtProperties;

    public RefreshToken getRefreshToken(String refreshToken, Long userId) {

        RefreshToken refreshTokenEntity = new RefreshToken();
        refreshTokenEntity.setUserId(userId);
        refreshTokenEntity.setToken(refreshToken);
        refreshTokenEntity.setExpiresAt(
                LocalDateTime.now().plusDays(jwtProperties.getRefresh())
        );
        refreshTokenEntity.setRevoked(false);
        refreshTokenEntity.setCreatedAt(LocalDateTime.now());

        return refreshTokenEntity;
    }
}
