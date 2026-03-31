package com.example.course;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") 
public class CatalogRequestController {

    private CatalogRequestService service;
    private RecaptchaService recaptchaService;

    public CatalogRequestController(CatalogRequestService service, RecaptchaService recaptchaService) {
        this.service = service;
        this.recaptchaService = recaptchaService;
    }

    @PostMapping("/catalog-request")
    public ResponseEntity<Map<String, Object>> submitRequest(
            @RequestBody CatalogRequest requestData, 
            HttpServletRequest request) throws Exception { 
        
        Map<String, Object> response = new HashMap<>();

        // 1. Verify CAPTCHA
        Double captchaScore = recaptchaService.verifyCaptcha(requestData.getCaptchaToken());
        if (captchaScore<0.5) {
            response.put("success", false);
            response.put("error", "CAPTCHA verification failed. Please try again.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
        requestData.setCaptchaScore(java.math.BigDecimal.valueOf(captchaScore));

        // 2. Extract client IP
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty()) {
            clientIp = request.getHeader("X-Real-IP"); 
        }
        if (clientIp == null || clientIp.isEmpty()) {
            clientIp = request.getRemoteAddr();
        } else {
            clientIp = clientIp.split(",")[0].trim(); 
        }

        // 3. Process and check for duplicates
        boolean isProcessed = service.processRequest(requestData, clientIp);

        // Handle 429 Duplicate Throttle
        if (!isProcessed) {
            response.put("success", false);
            response.put("error", "Internal error. Please wait our team will validate and get back to you.");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
        }

        // 4. Return 200 Success Response
        response.put("success", true);
        response.put("message", "Your catalog request has been submitted successfully!");
        response.put("request_id", "REQ-" + requestData.getId()); 
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}