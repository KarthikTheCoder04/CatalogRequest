package com.example.course;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;

@Component
public class ShopifyConsumer {
	
	Logger logger  = LoggerFactory.getLogger(ShopifyConsumer.class);

    @Value("${shopify.access.token:SHOPIFY_SECRECT_KEY}")
    private String shopifyAccessToken;
    
    private final CatalogRequestRepository dbRepo;
    
    public ShopifyConsumer(CatalogRequestRepository dbRepo) {
        this.dbRepo = dbRepo;
    }

    private static final String SHOPIFY_URL = "SHOPIFY_SECRECT_KEY";

    // Listens to the Apache Artemis Queue
    @JmsListener(destination = "shopifyOrderQueue", concurrency = "2")
    public void processShopifyOrder(CatalogRequest request) {
        logger.info("Artemis Consumer picked up task. Creating Shopify order for: " + request.getEmail());

        try {
            RestTemplate restTemplate = new RestTemplate();

            // Setup Headers 
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Shopify-Access-Token", shopifyAccessToken);

            // Constructing the Shopify Payload
            Map<String, Object> orderMap = new HashMap<>();
            Map<String, Object> orderDetails = new HashMap<>();
            
            // Adding shipping/billing info from the user's request
            Map<String, Object> address = new HashMap<>();
            address.put("first_name", request.getFirstName());
            address.put("last_name", request.getLastName());
            address.put("address1", request.getAddress());
            address.put("city", request.getCity());
            address.put("province", request.getState());
            address.put("zip", request.getZip());
            address.put("country", request.getCountry());
            address.put("phone", request.getPhone());

            orderDetails.put("email", request.getEmail());
            orderDetails.put("shipping_address", address);
            orderDetails.put("billing_address", address);

            // The exact SKU required
            Map<String, Object> lineItem = new HashMap<>();
            lineItem.put("sku", "RWCatalogs");
            lineItem.put("quantity", 1);
            lineItem.put("title", "Restaurantware Catalog");
            lineItem.put("price", "0.0");
            
            orderDetails.put("line_items", new Map[]{lineItem});
            orderMap.put("order", orderDetails);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(orderMap, headers);

         // Fire request to Shopify
            ResponseEntity<String> response = restTemplate.postForEntity(SHOPIFY_URL, entity, String.class);
            logger.info("Shopify API responded with status: " + response.getStatusCode());
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // 1. Parse the JSON string returned by Shopify
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.getBody());
                
                // 2. Extract the actual ID from the JSON {"order": {"id": 123456789}}
                String actualShopifyId = root.path("order").path("id").asText();
                String actualShopifyNumber = root.path("order").path("order_number").asText();
                
                logger.info("Successfully extracted Shopify Order ID: " + actualShopifyId);

                // 3. Save the REAL ID to the database instead of the hardcoded string
                dbRepo.updateShopifyStatus(request.getId(), actualShopifyId, actualShopifyNumber, "created");
            }

           

        } catch (Exception e) {
            System.err.println("Shopify order creation failed: " + e.getMessage());
            
            dbRepo.updateShopifyStatus(request.getId(), null,null, "failed");
            
        }
    }
}