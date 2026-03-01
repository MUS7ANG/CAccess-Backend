package kg.nurtelekom.qacloud.validation;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MultipartFileValidator.class)
@Documented
public @interface ValidFile {

    String message() default
            "Недопустимый файл. Разрешены PNG, JPEG, JPG, GIF, WEBP, PDF, MP4, WEBM, MPEG, quicktime до 50 МБ.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}


