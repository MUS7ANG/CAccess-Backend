package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.enums.ClientStatus;
import kg.nurtelekom.qacloud.model.Client;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;


public class ClientRowMapper implements RowMapper<Client> {

    @Override
    public Client mapRow(ResultSet rs, int rowNum) throws SQLException {
        Client client = new Client();

        client.setId(rs.getLong("id"));
        client.setClientSystemId(rs.getString("client_system_id"));
        client.setName(rs.getString("name"));
        client.setStoragePath(rs.getString("storage_path"));

        client.setApiKey(rs.getString("api_key"));

        Timestamp createdAtTimestamp = rs.getTimestamp("created_at");
        if (createdAtTimestamp != null) {
            client.setCreatedAt(createdAtTimestamp.toLocalDateTime());
        }

        Timestamp updatedAtTimestamp = rs.getTimestamp("updated_at");
        if (updatedAtTimestamp != null) {
            client.setUpdatedAt(updatedAtTimestamp.toLocalDateTime());
        }

        Timestamp deleteAtTimestamp = rs.getTimestamp("deleted_at");
        if (deleteAtTimestamp != null) {
            client.setDeletedAt(deleteAtTimestamp.toLocalDateTime());
        }

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            client.setStatus(ClientStatus.valueOf(statusStr));
        }

        return client;
    }
}

