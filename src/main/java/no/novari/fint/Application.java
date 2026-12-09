package no.novari.fint;

import no.fint.oauth.TokenService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackageClasses = {Application.class, TokenService.class})
public class Application {

    static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}
