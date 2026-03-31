package com.example.course;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
@PropertySource("classpath:Query.sql")
public class CatalogRequestRepository {

    private NamedParameterJdbcTemplate template;

    // Constructor Injection
    public CatalogRequestRepository(NamedParameterJdbcTemplate template) {
        this.template = template;
    }

    @Value("${checkDuplicate}")
    private String checkDuplicateSql;

    @Value("${insertRequest}")
    private String insertSql;

    public boolean isDuplicate(String email, String normalizedAddress, String clientIp) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("email", email);
        params.addValue("normalizedAddress", normalizedAddress);
        params.addValue("clientIp", clientIp);
        
        Integer count = template.queryForObject(checkDuplicateSql, params, Integer.class);
        return count != null && count > 0;
    }

    public long save(CatalogRequest req) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("firstName", req.getFirstName());
        params.addValue("lastName", req.getLastName());
        params.addValue("company", req.getCompany());
        params.addValue("jobTitle", req.getJobTitle());
        params.addValue("email", req.getEmail());
        params.addValue("phone", req.getPhone());
        params.addValue("address", req.getAddress());
        params.addValue("city", req.getCity());
        params.addValue("state", req.getState());
        params.addValue("zip", req.getZip());
        params.addValue("country", req.getCountry());
        params.addValue("notes", req.getNotes());
        params.addValue("physicalCatalog", req.getPhysicalCatalog());
        params.addValue("emailOthers", req.getEmailOthers());
        params.addValue("emailOthersAddresses", req.getEmailOthersAddresses());
        params.addValue("clientIp", req.getClientIp());
        params.addValue("normalizedAddress", req.getNormalizedAddress());
        params.addValue("captchaScore", req.getCaptchaScore());
        
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        template.update(insertSql, params, keyHolder, new String[]{"id"});
        
        return keyHolder.getKey() != null ? keyHolder.getKey().longValue() : 0L;
    }
    
    @Value("${updateShopifyStatus}")
    private String updateShopifySql;

    public void updateShopifyStatus(Long id, String shopifyOrderId, String shopifyOrderNumber, String status) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        params.addValue("id", id);
        params.addValue("orderId", shopifyOrderId);
        params.addValue("orderNumber", shopifyOrderNumber);
        params.addValue("status", status);
        template.update(updateShopifySql, params);
    }
    
    
}