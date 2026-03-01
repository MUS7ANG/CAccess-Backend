package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.model.Directory;
import lombok.NonNull;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class DirectoryRowMapper implements RowMapper<Directory> {

    @Override
    public Directory mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {

        Directory directory = new Directory();

        directory.setId(rs.getLong("id"));
        directory.setName(rs.getString("name"));
        directory.setSystem(rs.getBoolean("system"));
        directory.setDeleted(rs.getBoolean("deleted"));
        directory.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        directory.setClientId(rs.getLong("client_id"));

        return directory;
    }
}
