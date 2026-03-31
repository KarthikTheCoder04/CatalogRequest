package com.example.course;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class ShopifyProducer {

    private final JmsTemplate jmsTemplate;
    Logger logger  = LoggerFactory.getLogger(ShopifyConsumer.class);

    // Constructor Injection
    public ShopifyProducer(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void sendShopifyOrderTask(CatalogRequest request) {
        // Pushes the request object to the "shopifyOrderQueue" in Apache Artemis
        jmsTemplate.send("shopifyOrderQueue", session -> session.createObjectMessage(request));
        logger.info("Message sent to Artemis queue for async Shopify processing.");
    }
}