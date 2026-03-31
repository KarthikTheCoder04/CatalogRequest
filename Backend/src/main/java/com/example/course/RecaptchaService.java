package com.example.course;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;


@Service
public class RecaptchaService {

   
    @Value("${recaptcha.secret.key}")
    private String recaptchaSecret;

    //private static final String RECAPTCHA_VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

    public Double verifyCaptcha(String token) {
        if (token == null || token.isEmpty()) {
            return 0.0;
        }

        RestTemplate restTemplate = new RestTemplate();
        // Construct the URL with the secret and the token from the frontend
        String url = RECAPTCHA_VERIFY_URL + "?secret=" + recaptchaSecret + "&response=" + token;

        try {
            // Call Google's API
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(url, null, Map.class);
            
            // Check if the token is valid
            Boolean success = (Boolean) response.get("success");
            if (success != null && success) {
                // Extract the v3 score (e.g., 0.9) from the response map
                Object scoreObj = response.get("score");
                if (scoreObj instanceof Number) {
                    return ((Number) scoreObj).doubleValue();
                }
            }
            return 0.0;
            
        } catch (Exception e) {
        	return 0.0;
        }
    }
}