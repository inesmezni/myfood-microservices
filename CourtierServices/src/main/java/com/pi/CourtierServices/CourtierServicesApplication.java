package com.pi.CourtierServices;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class CourtierServicesApplication {

	public static void main(String[] args) {
		SpringApplication.run(CourtierServicesApplication.class, args);
	}

}
