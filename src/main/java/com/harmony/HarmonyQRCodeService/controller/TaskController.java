package com.harmony.HarmonyQRCodeService.controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.http.HttpStatus;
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
import java.util.Map;

/**
 * REST controller for QR code generation API endpoints.
 *
 * <p>This controller provides RESTful endpoints for generating QR codes with customizable
 * parameters. It supports dynamic content encoding, multiple image formats, various
 * sizes, and configurable error correction levels for enterprise-grade QR code generation.</p>
 *
 * <p>Thread-Safety: This controller is stateless and thread-safe.</p>
 *
 * @author Nii Amatey Tagoe
 * @version 1.0.0
 * @since 2025-12-01
 * @see com.google.zxing.qrcode.QRCodeWriter
 * @see org.springframework.web.bind.annotation.RestController
 */
@RestController
@RequestMapping("/api")
public class TaskController {

    /**
     * Health check endpoint to verify service availability.
     *
     * <p>This endpoint is typically used by load balancers, monitoring systems,
     * and orchestration platforms (e.g., Kubernetes) to determine service health.</p>
     *
     * @return ResponseEntity with 200 OK status indicating service is operational
     * @apiNote GET /api/health
     * @implNote No authentication required for health checks
     */
    @GetMapping("/health")
    public  ResponseEntity<Void> health() {
        return ResponseEntity.ok().build(); //Returns 200 OK
    }

    /**
     * Generates a QR code image with customizable parameters.
     *
     * <p>This endpoint creates QR codes with the following configurable options:
     * <ul>
     *   <li>Dynamic content encoding from user input</li>
     *   <li>Adjustable size between 150-350 pixels</li>
     *   <li>Four error correction levels (L=~7%, M=~15%, Q=~25%, H=~30% damage tolerance)</li>
     *   <li>Multiple output formats (PNG, JPEG, GIF)</li>
     * </ul>
     * </p>
     *
     * <p>Validation Priority: contents → size → correction → type</p>
     *
     * @param contents   the data to encode in the QR code (required, non-blank)
     * @param size       the width/height of the square QR code in pixels (optional, default: 250, range: 150-350)
     * @param correction the error correction level (optional, default: "L", values: L/M/Q/H)
     * @param type       the output image format (optional, default: "png", values: png/jpeg/gif)
     * @return ResponseEntity containing:
     *         <ul>
     *           <li>200 OK with QR code image as byte array on success</li>
     *           <li>400 BAD REQUEST with JSON error message on validation failure</li>
     *           <li>500 INTERNAL SERVER ERROR with JSON error message on generation failure</li>
     *         </ul>
     * @throws IOException if image serialization to byte array fails
     * @apiNote GET /api/qrcode?contents={data}&size={pixels}&correction={L|M|Q|H}&type={png|jpeg|gif}
     * @implSpec Error messages are returned in JSON format: {"error": "descriptive message"}
     */
    @GetMapping("/qrcode")
    public ResponseEntity<?> qrcode(@RequestParam String contents,
                                    @RequestParam(defaultValue = "250") int size,
                                    @RequestParam(defaultValue = "L") String correction,
                                    @RequestParam(defaultValue = "png") String type) throws IOException {

        /*
         * VALIDATION PHASE
         * Priority order ensures consistent error reporting when multiple parameters are invalid
         */

        // Priority 1: Validate contents - required field, cannot be empty or whitespace only
        if (contents == null || contents.isBlank()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "Contents cannot be null or blank"));
        }

        // Priority 2: Validate size - must be within practical QR code dimension limits
        // Minimum 150px ensures readability, maximum 350px prevents excessive memory usage
        if (size < 150 || size > 350 ) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "Image size must be between 150 and 350 pixels"));
        }

        // Priority 3: Validate error correction level
        // L=Low (~7%), M=Medium (~15%), Q=Quartile (~25%), H=High (~30%) error recovery
        if (!correction.equals("L") && !correction.equals("M") && !correction.equals("Q") && !correction.equals("H")) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "Permitted error correction levels are L, M, Q, and H"));
        }

        // Priority 4: Validate image format - limited to widely supported formats
        if (!type.equals("png") && !type.equals("jpeg") && !type.equals("gif")) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "Only png, jpeg and gif image types are supported"));
        }

        /*
         * CONFIGURATION PHASE
         * Map user inputs to appropriate Java objects and MIME types
         */

        // Map image format to Spring MediaType for proper Content-Type header
        MediaType contentType;
        switch (type) {
            case "gif":
                contentType = MediaType.IMAGE_GIF;
                break;
            case "png":
                contentType = MediaType.IMAGE_PNG;
                break;
            case "jpeg":
                contentType = MediaType.IMAGE_JPEG;
                break;
            default:
                contentType = MediaType.IMAGE_PNG;
        }

        // Map string correction level to ZXing ErrorCorrectionLevel enum
        // Higher levels provide better error recovery but reduce data capacity
        ErrorCorrectionLevel errorCorrectionLevel;
        switch (correction) {
            case "L":
                errorCorrectionLevel = ErrorCorrectionLevel.L; // ~7% error correction
                break;
            case "M":
                errorCorrectionLevel = ErrorCorrectionLevel.M; // ~15% error correction
                break;
            case "Q":
                errorCorrectionLevel = ErrorCorrectionLevel.Q; // ~25% error correction
                break;
            case "H":
                errorCorrectionLevel = ErrorCorrectionLevel.H; // ~30% error correction
                break;
            default:
                errorCorrectionLevel = ErrorCorrectionLevel.L; // Fallback to  the lowest correction
        }

        /*
         * QR CODE GENERATION PHASE
         * Use Google ZXing library to encode content into QR code matrix
         */
        BufferedImage bufferedImage;
        QRCodeWriter writer = new QRCodeWriter();
        try {
            // Configure QR code generation hints
            // UTF-8 is required: ZXing defaults to ISO-8859-1, which turns emoji and non-Latin text into '?'
            Map<EncodeHintType, ?> hints = Map.of(
                    EncodeHintType.ERROR_CORRECTION, errorCorrectionLevel,
                    EncodeHintType.CHARACTER_SET, "UTF-8");
            // Generate QR code as a bit matrix (2D boolean array)
            BitMatrix bitMatrix = writer.encode(contents, BarcodeFormat.QR_CODE, size, size, hints);
            // Convert bit matrix to BufferedImage for standard image processing
            bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
        }
        catch (WriterException e) {
            // WriterException indicates content encoding failure (e.g., content too long for size)
            // Return 500 as this is typically an unexpected server-side issue
            return ResponseEntity
                    // Handle WriterException - return internal server error
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("error", "Failed to generate QR code"));
        }

        /*
         * IMAGE SERIALIZATION PHASE
         * Convert BufferedImage to byte array in requested format
         */

        // Use try-with-resources to ensure ByteArrayOutputStream is properly closed
        try (var baos = new ByteArrayOutputStream()) {
            // Serialize BufferedImage to byte array in the requested format
            ImageIO.write(bufferedImage, type, baos); // writing the image in the PNG format
            byte[] bytes = baos.toByteArray();
            // Return successful response with appropriate content type and image data
            return ResponseEntity
                    .ok()
                    .contentType(contentType)
                    .body(bytes);
        }
        catch (IOException e) {
            // IOException during serialization is unexpected - let Spring handle it
            // This will typically result in a 500 Internal Server Error
            throw e;
        }
    }

    /**
     * Creates a BufferedImage filled with the specified color.
     *
     * <p>Utility method for generating simple colored images. Currently unused but retained
     * for potential future features like colored QR code backgrounds or placeholder images.</p>
     * @param color the fill color for the image
     * @param width the width of the image in pixels
     * @param height the height of the image in pixels
     * @return BufferedImage with specified dimensions filled with the given color
     */
    private static BufferedImage createImage(Color color, int width, int height) {
        // Create new BufferedImage with 8-bit RGB color model
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // Get Graphics2D context for drawing operations
        Graphics2D g = image.createGraphics();
        // Set the fill color
        g.setColor(color);
        // Fill entire image with the specified color
        g.fillRect(0, 0, width, height);

        // Release system resources used by graphics context
        // Critical for preventing memory leaks in high-volume scenarios
        g.dispose();
        return image;
    }
}
