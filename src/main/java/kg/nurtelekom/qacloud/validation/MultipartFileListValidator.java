package kg.nurtelekom.qacloud.validation;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

public class MultipartFileListValidator
        implements ConstraintValidator<ValidFileList, List<MultipartFile>> {

    private static final long MAX_FILE_SIZE = 50 * 1024 * 1024;

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/png",
            "image/jpeg",
            "image/jpg",
            "image/gif",
            "image/webp",
            "video/mp4",
            "video/webm",
            "video/mpeg",
            "video/quicktime",
            "application/pdf"
    );
    @Override
    public boolean isValid(List<MultipartFile> files,
                           ConstraintValidatorContext context) {

        if (files == null || files.isEmpty()) {
            return false;
        }

        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                return false;
            }

            if (file.getSize() > MAX_FILE_SIZE) {
                return false;
            }

            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
                return false;
            }
        }

        return true;
    }
}
