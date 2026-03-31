package com.example.course;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CatalogRequest implements Serializable {

    private Long id;
    private String firstName;
    private String lastName;
    private String company;
    private String jobTitle;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String zip;
    private String country;
    private String notes;
    private Boolean physicalCatalog = false;
    private Boolean emailOthers = false;
    private String emailOthersAddresses;
    private String clientIp;
    private String normalizedAddress;
    private String shopifyOrderId;
    private String shopifyOrderNumber;
    private String shopifyOrderStatus;
    private String status = "completed";
    private BigDecimal captchaScore;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String captchaToken;

    // --- GETTERS AND SETTERS ---

    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getZip() { return zip; }
    public void setZip(String zip) { this.zip = zip; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public Boolean getPhysicalCatalog() { return physicalCatalog; }
    public void setPhysicalCatalog(Boolean physicalCatalog) { this.physicalCatalog = physicalCatalog; }
    public Boolean getEmailOthers() { return emailOthers; }
    public void setEmailOthers(Boolean emailOthers) { this.emailOthers = emailOthers; }
    public String getEmailOthersAddresses() { return emailOthersAddresses; }
    public void setEmailOthersAddresses(String emailOthersAddresses) { this.emailOthersAddresses = emailOthersAddresses; }
    public String getClientIp() { return clientIp; }
    public void setClientIp(String clientIp) { this.clientIp = clientIp; }
    public String getNormalizedAddress() { return normalizedAddress; }
    public void setNormalizedAddress(String normalizedAddress) { this.normalizedAddress = normalizedAddress; }
    public String getShopifyOrderId() { return shopifyOrderId; }
    public void setShopifyOrderId(String shopifyOrderId) { this.shopifyOrderId = shopifyOrderId; }
    public String getShopifyOrderNumber() { return shopifyOrderNumber; }
    public void setShopifyOrderNumber(String shopifyOrderNumber) { this.shopifyOrderNumber = shopifyOrderNumber; }
    public String getShopifyOrderStatus() { return shopifyOrderStatus; }
    public void setShopifyOrderStatus(String shopifyOrderStatus) { this.shopifyOrderStatus = shopifyOrderStatus; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getCaptchaScore() { return captchaScore; }
    public void setCaptchaScore(BigDecimal captchaScore) { this.captchaScore = captchaScore; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getCaptchaToken() { return captchaToken; }
    public void setCaptchaToken(String captchaToken) { this.captchaToken = captchaToken; }
}