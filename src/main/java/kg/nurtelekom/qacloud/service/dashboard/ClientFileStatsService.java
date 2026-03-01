package kg.nurtelekom.qacloud.service.dashboard;

import kg.nurtelekom.qacloud.dto.dashboard.AllClientsFileStatsDto;
import kg.nurtelekom.qacloud.dto.dashboard.ClientFileStatsDto;
import kg.nurtelekom.qacloud.dto.dashboard.DiskStatsDto;
import kg.nurtelekom.qacloud.repository.dashboard.DashboardStatsRepository;
import kg.nurtelekom.qacloud.util.SizeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientFileStatsService {
    private final DashboardStatsRepository repository;
    private final DiskStatsService diskStatsService;

    public List<AllClientsFileStatsDto> getTopClientsByFileCount(int limit) {
        List<AllClientsFileStatsDto> stats = repository.findTopClientsByFileCount(limit);

        return stats
                .stream()
                .map(c -> new AllClientsFileStatsDto(
                        c.clientId(),
                        c.clientName(),
                        c.fileCount(),
                        SizeUtils.bytesToMB(c.totalSizeBytes())
                ))
                .toList();
    }

    public double getTotalSizeBytes() {

        return SizeUtils.bytesToMB(repository.findTotalSizeBytes());
    }

    public ClientFileStatsDto getClientDashboard(Long clientId) {
        ClientFileStatsDto clientStats = repository.getClientFileStats(clientId);

        DiskStatsDto diskStats = diskStatsService.getDiskStats();

        return new ClientFileStatsDto(
                clientStats.fileCount(),
                clientStats.totalSizeMB(),
                diskStats
        );
    }
}
