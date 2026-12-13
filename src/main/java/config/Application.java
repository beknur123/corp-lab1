package config;

import domain.Rule;
import domain.StopFactorRule;
import domain.TransitionRule;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = {"config", "persistence", "handler", "web", "client"})
@ConfigurationPropertiesScan(basePackages = {"config"})
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    public Rule transitionRule() {
        return new TransitionRule();
    }

    @Bean
    public Rule stopFactorRule() {
        return new StopFactorRule();
    }
}