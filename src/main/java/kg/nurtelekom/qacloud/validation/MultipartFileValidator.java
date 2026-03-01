package kg.nurtelekom.qacloud.validation;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class MultipartFileValidator implements ConstraintValidator<ValidFile, MultipartFile> {

    private static final List<String> ALLOWED_TYPES = List.of(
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

    private static final long MAX_SIZE = 50 * 1024 * 1024;

    @Override
    public boolean isValid(MultipartFile file,
                           ConstraintValidatorContext context) {

        if (file == null || file.isEmpty()) {
            return false;
        }

        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            return false;
        }

        return file.getSize() <= MAX_SIZE;
    }




}

