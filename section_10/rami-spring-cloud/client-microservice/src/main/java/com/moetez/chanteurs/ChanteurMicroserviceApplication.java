package com.moetez.chanteurs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
@EnableFeignClients
public class ChanteurMicroserviceApplication {
    @Bean
    public WebClient webClient(){
        return WebClient.builder().build();
    }


    public static void main(String[] args) {
        SpringApplication.run(ChanteurMicroserviceApplication.class, args);
    }

}

