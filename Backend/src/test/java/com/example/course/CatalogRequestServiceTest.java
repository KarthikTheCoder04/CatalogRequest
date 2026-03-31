package com.example.course;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

import static org.mockito.Mockito.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


@ExtendWith(MockitoExtension.class)// Initializes
class CatalogRequestServiceTest {
	
	@Mock
	private CatalogRequestRepository dbRepo;
	@Mock
	private ShopifyProducer  shopifyProducer;
	@Mock 
	private EmailService emailService;
	
	@InjectMocks
	private CatalogRequestService catalogRequestService;
	
	private CatalogRequest request;
	
	@BeforeEach
	void setup() {
		request = new CatalogRequest();
		request.setFirstName("John");
        request.setEmail("Test@Example.com");
        request.setAddress("123 Main St");
        request.setCity("Chicago");
        request.setState("IL");
        request.setZip("60601");
        request.setCountry("USA");
	}
	

	@Test
	void processRequest_Success_ShouldSaveAndTriggerEvents() {
		when(dbRepo.isDuplicate(anyString(), anyString(),anyString())).thenReturn(false);
		when(dbRepo.save(any(CatalogRequest.class))).thenReturn(101L);
		request.setPhysicalCatalog(true);
		request.setEmailOthers(true);
		request.setEmailOthersAddresses("friend@example.com");
		
		boolean result = catalogRequestService.processRequest(request, "127.0.0.1");
		
		assertTrue(result,"Service should return true for a successful process");
		assertEquals("test@example.com", request.getEmail(),"Email should be lowercase");
		assertEquals(101L, request.getId(),"Generated ID should be set in the request object");
		
		verify(dbRepo,times(1)).save(request);
		verify(shopifyProducer, times(1)).sendShopifyOrderTask(request);
		verify(emailService, times(1)).sendCatalogEmail(anyList(), eq("John"));
	}
	
	
	@Test
	void processRequest_Duplicate_ShouldReturnFalse() {
		when(dbRepo.isDuplicate(anyString(), anyString(), anyString())).thenReturn(true);
		
		boolean result  = catalogRequestService.processRequest(request, "127.0.0.1");
		
		assertFalse(result,"Service should return false when a duplicate is found");
		
		verify(dbRepo,never()).save(any());
		verify(shopifyProducer,never()).sendShopifyOrderTask(any());
	}

}
