package com.example.course;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    private static final String NOTIFICATION_API_URL = "http://192.168.16.212:8069/api/v1/notification/email";
    Logger logger  = LoggerFactory.getLogger(EmailService.class);

    @Async
    public void sendCatalogEmail(List<String> toEmails, String userName) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            // Set Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Construct the Payload 
            Map<String, Object> payload = new HashMap<>();
            payload.put("emailTemplateId", "fb261aa5-d372-584f-ba18-a5154dec7f15");
            payload.put("toAddresses", toEmails); // The array of emails from the frontend
            payload.put("ccAddresses", Arrays.asList("karthik@rw.team"));
            payload.put("bccAddresses", Arrays.asList("dhanagopal@rw.team"));
            payload.put("emailSubject", "Final Evaluation");
            
            // Construct the inner emailContent object
            Map<String, String> emailContent = new HashMap<>();
            emailContent.put("userName", userName); 
            emailContent.put("fileName", "RW Catalogs");
            emailContent.put("message", "Below is your RW Catalog");
            emailContent.put("status", "Sent via Automated System");
            
            payload.put("emailContent", emailContent);
            payload.put("sentFrom", "karthik@rw.team");
            payload.put("isAlertEnvConfigured", true);
            payload.put("alertType", "INFO");
            payload.put("mailType", "TRANSCATION"); 
            payload.put("attachments", "SGVsbG8gV29ybGQ=");
            payload.put("attachmentName", "test");

            // Build request entity and send
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(NOTIFICATION_API_URL, entity, String.class);
            
            System.out.println("Email Notification API triggered. Status: " + response.getStatusCode());
            logger.info("Mail part is disabled");
            

        } catch (Exception e) {
            System.err.println("Failed to trigger Notification API: " + e.getMessage());
        }
    }
}