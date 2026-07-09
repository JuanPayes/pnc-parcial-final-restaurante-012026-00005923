package com.uca.pncparcialfinalrestaurante;

import com.uca.pncparcialfinalrestaurante.security.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties.class)
public class PncParcialFinalRestauranteApplication {

    public static void main(String[] args) {
        SpringApplication.run(PncParcialFinalRestauranteApplication.class, args);
    }

}
