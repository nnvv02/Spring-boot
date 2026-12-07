package ua.edu.bookcatalog.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.edu.bookcatalog.config.AppProperties;

@RestController
public class AppInfoController {

    private final AppProperties appProperties;
    private final Environment environment;
    private final int serverPort;

    public AppInfoController(
            AppProperties appProperties,
            Environment environment,
            @Value("${server.port:8080}") int serverPort
    ) {
        this.appProperties = appProperties;
        this.environment = environment;
        this.serverPort = serverPort;
    }

    @GetMapping(value = "/api/info", produces = "application/json;charset=UTF-8")
    public AppInfoResponse getAppInfo() {
        return new AppInfoResponse(
                appProperties.getName(),
                appProperties.getVersion(),
                appProperties.getDescription(),
                appProperties.getAuthor(),
                appProperties.getEnvironment(),
                serverPort,
                activeProfiles()
        );
    }

    @GetMapping(value = "/api/me", produces = "application/json;charset=UTF-8")
    public CurrentUserResponse getCurrentUser(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .map(authority -> authority.startsWith("ROLE_")
                        ? authority.substring("ROLE_".length())
                        : authority)
                .toList();
        return new CurrentUserResponse(authentication.getName(), roles);
    }

    private List<String> activeProfiles() {
        String[] profiles = environment.getActiveProfiles();
        return profiles.length == 0 ? List.of("default") : List.of(profiles);
    }

    public record AppInfoResponse(
            String name,
            String version,
            String description,
            String author,
            String environment,
            int serverPort,
            List<String> activeProfiles
    ) {
    }

    public record CurrentUserResponse(String username, List<String> roles) {
    }
}
