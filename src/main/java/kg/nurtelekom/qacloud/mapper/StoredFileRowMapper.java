package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.enums.ClientStatus;
import kg.nurtelekom.qacloud.model.Client;
import kg.nurtelekom.qacloud.model.StoredFile;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class StoredFileRowMapper implements RowMapper<StoredFile> {

    @Override
    public StoredFile mapRow(ResultSet rs, int rowNum) throws SQLException {

        Client client = Client.builder()
                .id(rs.getLong("c_id"))
                .clientSystemId(rs.getString("c_client_system_id"))
                .name(rs.getString("c_name"))
                .storagePath(rs.getString("storage_path"))
                .status(ClientStatus.valueOf(rs.getString("status")))
                .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                .updatedAt(rs.getTimestamp("updated_at") != null
                        ? rs.getTimestamp("updated_at").toLocalDateTime()
                        : null)
                .deletedAt(rs.getTimestamp("c_deleted_at") != null
                        ? rs.getTimestamp("c_deleted_at").toLocalDateTime()
                        : null)
                .build();

        return StoredFile.builder()
                .id(rs.getLong("id"))
                .client(client)
                .originalFilename(rs.getString("original_filename"))
                .storedFilename(rs.getString("stored_filename"))
                .contentType(rs.getString("content_type"))
                .size(rs.getLong("size"))
                .path(rs.getString("path"))
                .isDeleted(rs.getBoolean("deleted"))
                .deletedAt(rs.getTimestamp("deleted_at") != null
                        ? rs.getTimestamp("deleted_at").toLocalDateTime()
                        : null)
                .uploadedAt(rs.getTimestamp("uploaded_at").toLocalDateTime())
                .build();
    }

}
