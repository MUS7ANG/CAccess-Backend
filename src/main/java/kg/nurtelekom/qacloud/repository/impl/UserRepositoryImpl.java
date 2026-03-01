package kg.nurtelekom.qacloud.repository.impl;

import kg.nurtelekom.qacloud.mapper.UserRowMapper;
import kg.nurtelekom.qacloud.model.User;
import kg.nurtelekom.qacloud.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {
    private final JdbcClient jdbcClient;
    private final UserRowMapper userRowMapper;

    @Override
    public Optional<User> findByUsername(String username) {
        return jdbcClient
                .sql("""
                        SELECT *
                        FROM qa_cloud.public.users
                        WHERE username = :username
                                          AND status = 'ACTIVE'
                        """)
                .param("username", username)
                .query(userRowMapper)
                .optional();
    }

    @Override
    public Optional<User> findById(Long id) {
        return jdbcClient
                .sql("""
                        SELECT *
                        FROM qa_cloud.public.users
                        WHERE id = :id
                        """)
                .param("id", id)
                .query(userRowMapper)
                .optional();
    }

    @Override
    public List<User> findAll() {
        return jdbcClient
                .sql("""
                        SELECT *
                        FROM qa_cloud.public.users
                        ORDER BY created_at DESC
                        """)
                .query(userRowMapper)
                .list();
    }

    @Override
    public List<User> findByClientId(Long clientId) {
        return jdbcClient
                .sql("""
                        SELECT *
                        FROM qa_cloud.public.users
                        WHERE client_id = :clientId
                        ORDER BY created_at DESC
                        """)
                .param("clientId", clientId)
                .query(userRowMapper)
                .list();
    }

    @Override
    public Long create(User user) {
        return jdbcClient.sql("""
                        INSERT INTO qa_cloud.public.users
                        (username, password, role, status, client_id, created_at, updated_at)
                        VALUES
                        (:username, :password, :role, :status, :client_id, :created_at, :updated_at)
                        RETURNING id
                        """)
                .param("username", user.getUsername())
                .param("password", user.getPassword())
                .param("role", user.getRole().name())
                .param("status", user.getStatus().name())
                .param("client_id", user.getClientId())
                .param("created_at", LocalDateTime.now())
                .param("updated_at", LocalDateTime.now())
                .query(Long.class)
                .single();
    }

    @Override
    public void update(Long id, User user) {
        jdbcClient.sql("""
                        UPDATE qa_cloud.public.users
                        SET username = :username,
                            password = :password,
                            role = :role,
                            status = :status,
                            client_id = :client_id,
                            updated_at = :updated_at
                        WHERE id = :id
                        """)
                .param("id", id)
                .param("username", user.getUsername())
                .param("password", user.getPassword())
                .param("role", user.getRole().name())
                .param("status", user.getStatus().name())
                .param("client_id", user.getClientId())
                .param("updated_at", LocalDateTime.now())
                .update();
    }

    @Override
    public void deleteById(Long id) {
        jdbcClient.sql("""
                        DELETE FROM qa_cloud.public.users
                        WHERE id = :id
                        """)
                .param("id", id)
                .update();
    }

    @Override
    public void hardDeleteByClientId(Long clientId) {
        jdbcClient.sql("""
                        DELETE FROM qa_cloud.public.users
                        WHERE client_id = :clientId
                        """)
                .param("clientId", clientId)
                .update();
    }

    @Override
    public boolean existsByUsername(String username) {
        return jdbcClient
                .sql("""
                        SELECT COUNT(*) > 0
                        FROM qa_cloud.public.users
                        WHERE username = :username
                        """)
                .param("username", username)
                .query(Boolean.class)
                .single();
    }
}
