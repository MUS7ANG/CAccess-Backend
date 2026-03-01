package kg.nurtelekom.qacloud.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
@Setter
public class JwtProperties {
    @Value("${security.jwt.secret}")
    private String secret;

    @Value("${security.jwt.access}")
    private Long access;

    @Value("${security.jwt.refresh}")
    private Long refresh;
}
