package com.harmony.HarmonyQRCodeService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot application entry point for the Harmony QR Code Service.
 * Provides REST API endpoints for QR code generation and manipulation.
 */
@SpringBootApplication
public class HarmonyQrCodeServiceApplication {

    /**
     * Main method to bootstrap and launch the Spring Boot application.
     *
     * @param args command-line arguments passed to the application
     */
	public static void main(String[] args) {
		SpringApplication.run(HarmonyQrCodeServiceApplication.class, args);
	}

}
