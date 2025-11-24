package com.harmony.HarmonyQRCodeService.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.BufferedImageHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;

import java.awt.image.BufferedImage;

/**
 * Spring configuration class for HTTP message converters.
 * Registers custom converters for handling specific media types in HTTP requests/responses.
 */
@Configuration
public class TaskConfiguration {

    /**
     * Registers a message converter for BufferedImage serialization/deserialization.
     * Enables automatic conversion of BufferedImage objects to/from image formats (PNG, JPEG, etc.)
     * in HTTP request and response bodies.
     *
     * @return HttpMessageConverter for BufferedImage handling
     */
    @Bean
    public HttpMessageConverter<BufferedImage> bufferedImageHttpMessageConverter() {
        return new BufferedImageHttpMessageConverter();
    }
}
