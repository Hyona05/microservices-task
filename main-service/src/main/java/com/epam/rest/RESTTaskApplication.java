package com.epam.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.epam.rest.client")
@SpringBootApplication
public class RESTTaskApplication {

    public static void main(String[] args) {
        SpringApplication.run(RESTTaskApplication.class, args);
    }

}
