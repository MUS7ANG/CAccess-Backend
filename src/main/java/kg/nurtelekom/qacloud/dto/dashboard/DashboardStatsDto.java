package kg.nurtelekom.qacloud.dto.dashboard;

public record DashboardStatsDto(
        DiskStatsDto disk,
        long totalClients,
        long totalFiles
) {}
