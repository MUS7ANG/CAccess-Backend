package kg.nurtelekom.qacloud.util;

import kg.nurtelekom.qacloud.exception.InvalidDirectoryNameException;

import java.util.regex.Pattern;

public class DirectoryNameValidator {

    private static final Pattern VALID_NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+$");

    public static void validateDirectoryName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDirectoryNameException("Имя директории не может быть пустым");
        }

        if (!VALID_NAME_PATTERN.matcher(name).matches()) {
            throw new InvalidDirectoryNameException(
                "Имя директории может содержать только латинские буквы, цифры, дефис (-) и подчеркивание (_)"
            );
        }
    }
}