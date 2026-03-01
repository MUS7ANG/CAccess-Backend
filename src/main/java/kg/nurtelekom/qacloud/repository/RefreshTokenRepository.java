package kg.nurtelekom.qacloud.repository;

import kg.nurtelekom.qacloud.model.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository {
    void save(RefreshToken token);

    void revokeAllByClientId(Long clientId);

    Optional<RefreshToken> findByToken(String token);

    void revokeByToken(String token);
}
