package kg.nurtelekom.qacloud.dto.dashboard;

public record DiskStatsDto(
        double totalGB,
        double freeGB,
        double usedGB,
        double usedPercent
) {}

