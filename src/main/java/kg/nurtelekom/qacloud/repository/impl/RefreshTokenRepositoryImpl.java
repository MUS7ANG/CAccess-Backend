package kg.nurtelekom.qacloud.repository.impl;

import kg.nurtelekom.qacloud.mapper.RefreshTokenRowMapper;
import kg.nurtelekom.qacloud.model.RefreshToken;
import kg.nurtelekom.qacloud.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@RequiredArgsConstructor
@Repository
public class RefreshTokenRepositoryImpl implements RefreshTokenRepository {
    private final JdbcClient jdbcClient;

    @Override
    public Optional<RefreshToken> findByToken(String token) {

        return jdbcClient
                .sql("""
                           SELECT * FROM qa_cloud.public.refresh_tokens
                           WHERE token = :token
                        """)
                .param("token", token)
                .query(new RefreshTokenRowMapper())
                .optional();
    }

    @Override
    public void revokeByToken(String token) {

        jdbcClient
                .sql("""
                            UPDATE qa_cloud.public.refresh_tokens
                            SET revoked = TRUE
                            WHERE token = :token
                        """)
                .param("token", token)
                .update();
    }

    @Override
    public void save(RefreshToken token) {

        jdbcClient
                .sql("""
                            INSERT INTO qa_cloud.public.refresh_tokens(client_id, token, expires_at, revoked, created_at)
                            VALUES(:client_id, :token, :expires_at, :revoked, :created_at)
                        """)
                .param("client_id", token.getUserId())
                .param("token", token.getToken())
                .param("expires_at", token.getExpiresAt())
                .param("revoked", token.isRevoked())
                .param("created_at", token.getCreatedAt())
                .update();
    }

    @Override
    public void revokeAllByClientId(Long clientId) {

        jdbcClient
                .sql("""
                            UPDATE qa_cloud.public.refresh_tokens
                            SET revoked = TRUE
                            WHERE client_id = :clientId
                                AND revoked = FALSE
                        """)
                .param("clientId", clientId)
                .update();
    }
}
