
package com.pi.KitchenServices;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class KitchenServicesApplication {
	public static void main(String[] args) {
		SpringApplication.run(KitchenServicesApplication.class, args);
	}
}
