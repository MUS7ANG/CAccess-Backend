package kg.nurtelekom.qacloud.dto.dashboard;

public record AllClientsFileStatsDto(
        long clientId,
        String clientName,
        long fileCount,
        double totalSizeBytes
) {}

