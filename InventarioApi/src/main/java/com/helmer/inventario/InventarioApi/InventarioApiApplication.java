package com.helmer.inventario.InventarioApi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.helmer.inventario")
@EnableJpaRepositories(basePackages = "com.helmer.inventario")
@EntityScan(basePackages = "com.helmer.inventario")
public class InventarioApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventarioApiApplication.class, args);
	}

}
