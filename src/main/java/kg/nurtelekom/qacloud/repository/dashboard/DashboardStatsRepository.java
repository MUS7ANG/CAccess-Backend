package kg.nurtelekom.qacloud.repository.dashboard;

import kg.nurtelekom.qacloud.dto.dashboard.AllClientsFileStatsDto;
import kg.nurtelekom.qacloud.dto.dashboard.ClientFileStatsDto;

import java.util.List;

public interface DashboardStatsRepository {
    Long findTotalClients();
    Long findTotalFiles();
    List<AllClientsFileStatsDto> findTopClientsByFileCount(int limit);
    double findTotalSizeBytes();

    ClientFileStatsDto getClientFileStats(long clientId);
}
