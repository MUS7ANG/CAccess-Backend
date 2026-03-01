package kg.nurtelekom.qacloud.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MultipartFileListValidator.class)
@Documented
public @interface ValidFileList {

    String message() default
            "Файлы должны быть формата (PNG, JPEG, JPG, GIF, WEBP, PDF, MP4, WEBM, MPEG, quicktime) и не превышать 50 МБ";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
