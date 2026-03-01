package kg.nurtelekom.qacloud.dto.dashboard;

public record ClientFileStatsDto(
        long fileCount,
        double totalSizeMB,
        DiskStatsDto disk
) {}

