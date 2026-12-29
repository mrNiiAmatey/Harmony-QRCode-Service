package com.harmony.HarmonyQRCodeService.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the TaskController QR code generation endpoints.
 *
 * @author Nii Amatey Tagoe
 * @version 1.0.0
 * @since 2025-12-01
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("QR Code API Integration Tests")
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // ================== Health Endpoint Tests ==================

    @Test
    @DisplayName("Health endpoint should return 200 OK")
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    // ================== QR Code Generation Success Tests ==================

    @Test
    @DisplayName("Should generate QR code with all valid parameters")
    void testGenerateQRCodeWithAllParameters() throws Exception {
        byte[] result = mockMvc.perform(get("/api/qrcode")
                        .param("contents", "Hello World")
                        .param("size", "250")
                        .param("correction", "M")
                        .param("type", "png"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        // Verify it's a valid image
        assertNotNull(result);
        assertTrue(result.length > 0);

        // Verify it can be read as an image
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(result));
        assertNotNull(image);
        assertEquals(250, image.getWidth());
        assertEquals(250, image.getHeight());
    }

    @Test
    @DisplayName("Should generate QR code with default parameters")
    void testGenerateQRCodeWithDefaults() throws Exception {
        byte[] result = mockMvc.perform(get("/api/qrcode")
                        .param("contents", "Test Content"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        // Verify default size (250x250)
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(result));
        assertEquals(250, image.getWidth());
        assertEquals(250, image.getHeight());
    }

    @Test
    @DisplayName("Should generate JPEG format QR code")
    void testGenerateJPEGQRCode() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "JPEG Test")
                        .param("type", "jpeg"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG));
    }

    @Test
    @DisplayName("Should generate GIF format QR code")
    void testGenerateGIFQRCode() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "GIF Test")
                        .param("type", "gif"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_GIF));
    }

    @Test
    @DisplayName("Should accept minimum size (150)")
    void testMinimumSize() throws Exception {
        byte[] result = mockMvc.perform(get("/api/qrcode")
                        .param("contents", "Min Size Test")
                        .param("size", "150"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(result));
        assertEquals(150, image.getWidth());
        assertEquals(150, image.getHeight());
    }

    @Test
    @DisplayName("Should accept maximum size (350)")
    void testMaximumSize() throws Exception {
        byte[] result = mockMvc.perform(get("/api/qrcode")
                        .param("contents", "Max Size Test")
                        .param("size", "350"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(result));
        assertEquals(350, image.getWidth());
        assertEquals(350, image.getHeight());
    }

    @Test
    @DisplayName("Should accept all error correction levels")
    void testAllErrorCorrectionLevels() throws Exception {
        String[] levels = {"L", "M", "Q", "H"};

        for (String level : levels) {
            mockMvc.perform(get("/api/qrcode")
                            .param("contents", "Error Level Test")
                            .param("correction", level))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.IMAGE_PNG));
        }
    }

    // ================== Validation Error Tests ==================

    @Test
    @DisplayName("Should return 400 when contents is missing")
    void testMissingContents() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("size", "250")
                        .param("type", "png"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when contents is empty")
    void testEmptyContents() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "")
                        .param("size", "250"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Contents cannot be null or blank"));
    }

    @Test
    @DisplayName("Should return 400 when contents is blank (spaces only)")
    void testBlankContents() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "   ")
                        .param("size", "250"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Contents cannot be null or blank"));
    }

    @Test
    @DisplayName("Should return 400 when size is below minimum")
    void testSizeBelowMinimum() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "Test")
                        .param("size", "149"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Image size must be between 150 and 350 pixels"));
    }

    @Test
    @DisplayName("Should return 400 when size is above maximum")
    void testSizeAboveMaximum() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "Test")
                        .param("size", "351"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Image size must be between 150 and 350 pixels"));
    }

    @Test
    @DisplayName("Should return 400 for invalid correction level")
    void testInvalidCorrectionLevel() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "Test")
                        .param("correction", "X"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Permitted error correction levels are L, M, Q, and H"));
    }

    @Test
    @DisplayName("Should return 400 for invalid image type")
    void testInvalidImageType() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "Test")
                        .param("type", "bmp"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("Only png, jpeg and gif image types are supported"));
    }

    // ================== Error Priority Tests ==================

    @Test
    @DisplayName("Should prioritize contents error over size error")
    void testContentsErrorPriority() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "")
                        .param("size", "100"))  // Invalid size
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Contents cannot be null or blank"));
    }

    @Test
    @DisplayName("Should prioritize size error over correction error")
    void testSizeErrorPriority() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "Test")
                        .param("size", "100")  // Invalid size
                        .param("correction", "X"))  // Invalid correction
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Image size must be between 150 and 350 pixels"));
    }

    @Test
    @DisplayName("Should prioritize correction error over type error")
    void testCorrectionErrorPriority() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "Test")
                        .param("correction", "X")  // Invalid correction
                        .param("type", "bmp"))  // Invalid type
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Permitted error correction levels are L, M, Q, and H"));
    }

    @Test
    @DisplayName("Should prioritize all errors correctly when all parameters are invalid")
    void testAllErrorsPriority() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "")  // Invalid
                        .param("size", "100")  // Invalid
                        .param("correction", "X")  // Invalid
                        .param("type", "bmp"))  // Invalid
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Contents cannot be null or blank"));
    }

    // ================== Special Cases Tests ==================

    @Test
    @DisplayName("Should handle long content strings")
    void testLongContent() throws Exception {
        String longContent = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. " +
                "Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.";

        mockMvc.perform(get("/api/qrcode")
                        .param("contents", longContent))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    @DisplayName("Should handle special characters in content")
    void testSpecialCharacters() throws Exception {
        String specialContent = "Special!@#$%^&*()_+-=[]{}|;:',.<>?/~`";

        mockMvc.perform(get("/api/qrcode")
                        .param("contents", specialContent))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    @DisplayName("Should handle URL as content")
    void testURLContent() throws Exception {
        String urlContent = "https://github.com/mrNiiAmatey/harmony-qrcode-service";

        mockMvc.perform(get("/api/qrcode")
                        .param("contents", urlContent))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    @DisplayName("Should handle numeric content")
    void testNumericContent() throws Exception {
        mockMvc.perform(get("/api/qrcode")
                        .param("contents", "1234567890"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    // ================== Frontend Support Tests ==================

    @Test
    @DisplayName("Should encode non-Latin text so that it scans back unchanged")
    void testUnicodeRoundTrip() throws Exception {
        String text = "Akwaaba 👋 Ɛte sɛn? 你好";

        byte[] png = mockMvc.perform(get("/api/qrcode").param("contents", text))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();

        var image = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(png));
        var bitmap = new com.google.zxing.BinaryBitmap(new com.google.zxing.common.HybridBinarizer(
                new com.google.zxing.client.j2se.BufferedImageLuminanceSource(image)));
        String decoded = new com.google.zxing.qrcode.QRCodeReader().decode(bitmap).getText();

        org.junit.jupiter.api.Assertions.assertEquals(text, decoded);
    }
}
