package kg.nurtelekom.qacloud.mapper;

import kg.nurtelekom.qacloud.dto.dashboard.AllClientsFileStatsDto;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;


public class ClientFileStatsRowMapper implements RowMapper<AllClientsFileStatsDto> {
    @Override
    public AllClientsFileStatsDto mapRow(ResultSet rs, int rowNum) throws SQLException {

        return new AllClientsFileStatsDto(
                rs.getLong("client_id"),
                rs.getString("client_name"),
                rs.getLong("file_count"),
                rs.getDouble("total_size_bytes")
        );
    }
}
