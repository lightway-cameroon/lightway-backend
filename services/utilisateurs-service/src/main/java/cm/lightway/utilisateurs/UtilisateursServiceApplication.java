package cm.lightway.utilisateurs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class UtilisateursServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UtilisateursServiceApplication.class, args);
    }
}
