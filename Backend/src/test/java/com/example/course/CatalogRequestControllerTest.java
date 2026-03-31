package com.example.course;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;



@WebMvcTest(CatalogRequestController.class)
@Import(JacksonAutoConfiguration.class)

class CatalogRequestControllerTest {
	
	ObjectMapper objectMapper = new ObjectMapper();
	
	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private CatalogRequestService service;
	
	@MockitoBean
	private RecaptchaService recaptchaService;
	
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
	void testSubmitRequest()throws Exception {
		
		CatalogRequest requestData  = new CatalogRequest();
		requestData.setFirstName("Karthik");
		requestData.setCaptchaToken("valid-token");
		
		when(recaptchaService.verifyCaptcha(requestData.getCaptchaToken())).thenReturn(0.9);
		when(service.processRequest(any(CatalogRequest.class), anyString())).thenReturn(true);
		
		
		String jsonRequest=null;
		try {
			jsonRequest = objectMapper.writeValueAsString(requestData);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		mockMvc.perform(post("/api/catalog-request")
				.content(jsonRequest)
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())// Check for 200 OK
				.andExpect(jsonPath("$.success").value(true))// Check that "success": true is in the JSON
				.andExpect(jsonPath("$.message").exists());// Check that a message was returned
				
		
	}
	
	
	@Test
	void testSubmitRequest_CaptchaFailure()throws Exception{
		
		CatalogRequest requestData  = new CatalogRequest();
		requestData.setFirstName("Karthik");
		requestData.setCaptchaToken("valid-token");
		
		when(recaptchaService.verifyCaptcha(requestData.getCaptchaToken())).thenReturn(0.1);
		String jsonRequest = objectMapper.writeValueAsString(requestData);
		
		mockMvc.perform(post("/api/catalog-request")
				.content(jsonRequest)
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.error").value("CAPTCHA verification failed. Please try again."));
	}
	
	
	
	@Test
	void testSubmitRequest_DuplicateThrottled() throws Exception {
		CatalogRequest requestData  = new CatalogRequest();
		requestData.setFirstName("Karthik");
		requestData.setCaptchaToken("valid-token");
		
		when(recaptchaService.verifyCaptcha(requestData.getCaptchaToken())).thenReturn(0.9);
		when(service.processRequest(any(CatalogRequest.class), anyString())).thenReturn(false);
		String jsonRequest = objectMapper.writeValueAsString(requestData);
		
		mockMvc.perform(post("/api/catalog-request")
				.content(jsonRequest)
				.contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isTooManyRequests())
				.andExpect(jsonPath("$.success").value(false))
				.andExpect(jsonPath("$.error").value("Internal error. Please wait our team will validate and get back to you."));
	}
	
}
