package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.model.RefreshToken;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class RefreshTokenRowMapper implements RowMapper<RefreshToken> {
    @Override
    public RefreshToken mapRow(ResultSet rs, int rowNum) throws SQLException {
        RefreshToken token = new RefreshToken();

        token.setId(rs.getLong("id"));
        token.setUserId(rs.getLong("client_id"));
        token.setToken(rs.getString("token"));
        token.setExpiresAt(rs.getTimestamp("expires_at").toLocalDateTime());
        token.setRevoked(rs.getBoolean("revoked"));
        token.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

        return token;
    }
}
