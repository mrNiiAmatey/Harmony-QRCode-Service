package com.harmony.HarmonyQRCodeService.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * REST controller for QR code generation API endpoints.
 * Handles health checks and QR code image generation.
 */
@RestController
@RequestMapping("/api")
public class TaskController {

    /**
     * Health check endpoint to verify service availability.
     *
     * @return ResponseEntity with 200 OK status
     */
    @GetMapping("/health")
    public  ResponseEntity<Void> health() {
        return ResponseEntity.ok().build(); //Returns 200 OK
    }

    /**
     * Generates a QR code image as PNG byte array.
     * Currently, returns a placeholder white image.
     *
     * @return ResponseEntity containing PNG image as byte array with appropriate content type
     * @throws IOException if image serialization fails
     */
    @GetMapping("/qrcode")
    public ResponseEntity<byte[]> qrcode() throws IOException {
        BufferedImage bufferedImage = createImage(Color.WHITE, 250, 250);

        try (var baos = new ByteArrayOutputStream()) {
            ImageIO.write(bufferedImage, "png", baos); // writing the image in the PNG format
            byte[] bytes = baos.toByteArray();
            return ResponseEntity
                    .ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(bytes);
        }
        catch (IOException e) {
            // Re-throw to be handled by Spring's exception handling mechanism
            throw e;
        }
    }

    /**
     * Creates a BufferedImage filled with the specified color.
     *
     * @param color the fill color for the image
     * @param width the width of the image in pixels
     * @param height the height of the image in pixels
     * @return BufferedImage with specified dimensions filled with the given color
     */
    private static BufferedImage createImage(Color color, int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        g.setColor(color);
        g.fillRect(0, 0, width, height);

        // Release system resources used by graphics context
        g.dispose();
        return image;
    }
}
