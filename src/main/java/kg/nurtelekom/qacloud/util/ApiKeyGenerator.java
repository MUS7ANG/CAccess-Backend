package kg.nurtelekom.qacloud.util;

import java.security.SecureRandom;
import java.util.Base64;

public class ApiKeyGenerator {
    
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final int API_KEY_LENGTH = 32;
    
    public static String generateApiKey() {
        byte[] randomBytes = new byte[API_KEY_LENGTH];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
}