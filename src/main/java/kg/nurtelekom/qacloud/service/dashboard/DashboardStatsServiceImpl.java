package kg.nurtelekom.qacloud.service.dashboard;

import kg.nurtelekom.qacloud.dto.dashboard.DashboardStatsDto;
import kg.nurtelekom.qacloud.dto.dashboard.DiskStatsDto;
import kg.nurtelekom.qacloud.repository.dashboard.DashboardStatsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardStatsServiceImpl implements DashboardStatsService {

    private final DiskStatsService diskStatsService;
    private final DashboardStatsRepository repository;

    @Override
    public DashboardStatsDto getDashboardStats() {
        Long totalClients = repository.findTotalClients();

        Long totalFiles = repository.findTotalFiles();

        DiskStatsDto diskStats = diskStatsService.getDiskStats();

        return new DashboardStatsDto(diskStats, totalClients, totalFiles);
    }
}

