package kg.nurtelekom.qacloud.service.dashboard;

import kg.nurtelekom.qacloud.dto.dashboard.DiskStatsDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class DiskStatsService {

    @Value("${qa.storage.root}")
    private String storagePath;
    private static final double BYTES_IN_GB = 1024.0 * 1024 * 1024;


    public DiskStatsDto getDiskStats() {
        File storage = new File(storagePath);

        long total = storage.getTotalSpace();
        long free = storage.getFreeSpace();
        long used = total - free;

        double totalGB = total / BYTES_IN_GB;
        double usedGB = used / BYTES_IN_GB;
        double freeGB = free / BYTES_IN_GB;

        double usedPercent = total > 0 ? (used * 100.0 / total) : 0;

        totalGB = Math.round(totalGB * 100.0) / 100.0;
        freeGB  = Math.round(freeGB * 100.0) / 100.0;
        usedGB  = Math.round(usedGB * 100.0) / 100.0;

        usedPercent = Math.round(usedPercent * 100.0) / 100.0;

        return new DiskStatsDto(totalGB, freeGB, usedGB, usedPercent);
    }
}

