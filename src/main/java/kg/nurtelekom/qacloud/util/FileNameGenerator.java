package kg.nurtelekom.qacloud.util;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class FileNameGenerator {

    private static final String UNSAFE_CHARS_PATTERN = "[^a-zA-Z0-9._-]";
    private static final String DOUBLE_DOT_PATTERN = "\\.\\.";
    private static final String PATH_SEPARATORS_PATTERN = "[\\\\/]";
    private static final String SAFE_REPLACEMENT = "_";

    public String generateStoredFilename(String originalFilename) {
        String uuid = UUID.randomUUID().toString();
        if (originalFilename == null || !originalFilename.contains(".")) {
            String baseName = originalFilename != null ? sanitizeFilename(originalFilename) : "file";
            return baseName + "_" + uuid;
        }
        int lastDotIndex = originalFilename.lastIndexOf('.');
        String nameWithoutExt = sanitizeFilename(originalFilename.substring(0, lastDotIndex));
        String ext = originalFilename.substring(lastDotIndex);
        return nameWithoutExt + "_" + uuid + ext;
    }

    private String sanitizeFilename(String filename) {
        if (filename == null) return "file";

        return filename.replaceAll(UNSAFE_CHARS_PATTERN, SAFE_REPLACEMENT)
                .replaceAll(DOUBLE_DOT_PATTERN, SAFE_REPLACEMENT)
                .replaceAll(PATH_SEPARATORS_PATTERN, SAFE_REPLACEMENT);
    }
}