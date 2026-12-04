package ua.edu.bookcatalog.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class StartupInfoLogger implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(StartupInfoLogger.class);

    private final AppProperties appProperties;
    private final Environment environment;

    public StartupInfoLogger(AppProperties appProperties, Environment environment) {
        this.appProperties = appProperties;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        String[] activeProfiles = environment.getActiveProfiles();
        String profiles = activeProfiles.length == 0 ? "default" : String.join(", ", activeProfiles);

        LOGGER.info(
                "Application configuration: name='{}', version='{}', description='{}', author='{}', "
                        + "environment='{}', activeProfiles='{}'",
                appProperties.getName(),
                appProperties.getVersion(),
                appProperties.getDescription(),
                appProperties.getAuthor(),
                appProperties.getEnvironment(),
                profiles
        );
    }
}
