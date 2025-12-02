package com.harmony.HarmonyQRCodeService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot application entry point for the Harmony QR Code Service.
 *
 * <p>This service provides a RESTful API for generating QR codes with customizable
 * parameters including size, image format, error correction levels, and encoded content.
 * The service is designed to be scalable, maintainable, and production-ready.</p>
 *
 * <p>The {@code @SpringBootApplication} annotation is a convenience annotation that combines:
 * <ul>
 *   <li>{@code @Configuration} - Marks this as a configuration class</li>
 *   <li>{@code @EnableAutoConfiguration} - Enables Spring Boot's auto-configuration mechanism</li>
 *   <li>{@code @ComponentScan} - Enables component scanning from this package downward</li>
 * </ul>
 * </p>
 *
 * <p>Default configuration can be overridden via:
 * <ul>
 *   <li>application.properties or application.yml in src/main/resources</li>
 *   <li>Environment variables (e.g., SERVER_PORT=9090)</li>
 *   <li>Command-line arguments (e.g., --server.port=9090)</li>
 * </ul>
 * </p>
 *
 * @author Nii Amatey Tagoe
 * @version 1.0.0
 * @since 2025-12-01
 * @see org.springframework.boot.SpringApplication
 * @see org.springframework.boot.autoconfigure.SpringBootApplication
 * @see com.harmony.HarmonyQRCodeService.controller.TaskController
 */
@SpringBootApplication
public class HarmonyQrCodeServiceApplication {
    /**
     * Application entry point that bootstraps and launches the Spring Boot application.
     *
     * <p>This method delegates to {@link SpringApplication#run(Class, String...)} which:
     * <ol>
     *   <li>Creates an appropriate {@code ApplicationContext} based on classpath</li>
     *   <li>Registers a {@code CommandLinePropertySource} to expose command-line arguments as Spring properties</li>
     *   <li>Refreshes the application context, loading all singleton beans</li>
     *   <li>Triggers any {@code CommandLineRunner} or {@code ApplicationRunner} beans</li>
     *   <li>Starts the embedded web server (default: Tomcat on port 8080)</li>
     * </ol>
     * </p>
     *
     * <p>The application exposes the following endpoints by default:
     * <ul>
     *   <li>GET /api/health - Service health check</li>
     *   <li>GET /api/qrcode - QR code generation with parameters</li>
     * </ul>
     * </p>
     *
     * <p>Common runtime configurations:
     * <ul>
     *   <li>Port: --server.port=8080 (default)</li>
     *   <li>Profile: --spring.profiles.active=prod</li>
     *   <li>Config location: --spring.config.location=file:/config/</li>
     * </ul>
     * </p>
     *
     * @param args command-line arguments passed to the application. These override any
     *             configuration defined in property files. Format: --property=value
     * @throws org.springframework.beans.factory.BeanCreationException if bean initialization fails
     * @throws org.springframework.boot.web.server.PortInUseException if the configured port is already in use
     * @throws org.springframework.context.ApplicationContextException if context creation fails
     * @implNote The application will gracefully shut down on SIGTERM signal (e.g., Ctrl+C)
     * @apiNote Default URL: http://localhost:8080/api/health
     */
	public static void main(String[] args) {
		SpringApplication.run(HarmonyQrCodeServiceApplication.class, args);
	}

}
