package com.harmony.HarmonyQRCodeService.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TaskController {

    @GetMapping("/health")
    public  ResponseEntity<Void> health() {
        return ResponseEntity.ok().build(); //Returns 200 OK
    }

    @GetMapping("/qrcode")
    public ResponseEntity<Void> qrcode() {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build(); //Returns 501 NOT IMPLEMENTED
    }
}
