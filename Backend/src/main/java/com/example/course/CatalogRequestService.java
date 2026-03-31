package com.example.course;

import org.springframework.stereotype.Service;

@Service
public class CatalogRequestService {

	private final CatalogRequestRepository dbRepo;
	private final ShopifyProducer shopifyProducer;
	private final EmailService emailService;

	// Constructor Injection
	public CatalogRequestService(CatalogRequestRepository dbRepo, ShopifyProducer shopifyProducer,
			EmailService emailService) {
		this.dbRepo = dbRepo;
		this.shopifyProducer = shopifyProducer;
		this.emailService = emailService;
	}

	public boolean processRequest(CatalogRequest req, String clientIp) {
		// 1. Normalize Email
		String normalizedEmail = req.getEmail() != null ? req.getEmail().trim().toLowerCase() : "";
		req.setEmail(normalizedEmail);

		// 2. Normalize Address:
		String rawAddress = (req.getAddress() + req.getCity() + req.getState() + req.getZip() + req.getCountry());
		String normalizedAddress = rawAddress.trim().toLowerCase().replaceAll("\\s+", "");
		req.setNormalizedAddress(normalizedAddress);

		// 3. Set IP
		req.setClientIp(clientIp);

		// 4. Check for duplicates within 30 days
		if (dbRepo.isDuplicate(normalizedEmail, normalizedAddress, clientIp)) {
			return false; // Duplicate found
		}

		// 5. Save to Database and get the ID
		long generatedId = dbRepo.save(req);
		req.setId(generatedId);

		// 6. Artemis Async Trigger for Shopify
		if (Boolean.TRUE.equals(req.getPhysicalCatalog())) {
			shopifyProducer.sendShopifyOrderTask(req);
		}
		
		
		// 7. Email Notification Trigger
		if (Boolean.TRUE.equals(req.getEmailOthers()) && req.getEmailOthersAddresses() != null) {

			// Clean up the comma-separated string into a List of emails
			String[] emailArray = req.getEmailOthersAddresses().split(",");
			java.util.List<String> emailList = new java.util.ArrayList<>();
			for (String e : emailArray) {
				emailList.add(e.trim());
			}

			// Pass the requester's first name to personalize the email payload
			String requesterName = req.getFirstName();

			// Send the API request!
			emailService.sendCatalogEmail(emailList, requesterName);
		}

		return true;
	}
}