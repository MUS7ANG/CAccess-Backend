package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.model.Directory;
import kg.nurtelekom.qacloud.model.StoredFile;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class StoredFileWithDirectoryRowMapper implements RowMapper<StoredFile> {

    @Override
    public StoredFile mapRow(ResultSet rs, int rowNum) throws SQLException {

        Directory directory = Directory.builder()
                .id(rs.getLong("d_id"))
                .clientId(rs.getLong("d_client_id"))
                .name(rs.getString("d_name"))
                .isSystem(rs.getBoolean("d_is_system"))
                .isDeleted(rs.getBoolean("d_is_deleted"))
                .build();

        return StoredFile.builder()
                .id(rs.getLong("id"))
                .originalFilename(rs.getString("original_filename"))
                .storedFilename(rs.getString("stored_filename"))
                .directory(directory)
                .size(rs.getLong("size"))
                .uploadedAt(rs.getTimestamp("uploaded_at").toLocalDateTime())
                .build();
    }
}
