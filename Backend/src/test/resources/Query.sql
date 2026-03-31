-- Check for 30-day duplicates 
checkDuplicate=SELECT COUNT(*) FROM catalog_requests WHERE created_at >= NOW() - INTERVAL 30 DAY AND (email = :email AND normalized_address = :normalizedAddress AND client_ip = :clientIp)

-- Insert the catalog request
insertRequest=INSERT INTO catalog_requests (first_name, last_name, company, job_title, email, phone, address, city, state, zip, country, notes, physical_catalog, email_others, email_others_addresses, client_ip, normalized_address, captcha_score) VALUES (:firstName, :lastName, :company, :jobTitle, :email, :phone, :address, :city, :state, :zip, :country, :notes, :physicalCatalog, :emailOthers, :emailOthersAddresses, :clientIp, :normalizedAddress, :captchaScore)

-- Update Shopify Order Status
updateShopifyStatus=UPDATE catalog_requests SET shopify_order_id = :orderId, shopify_order_number = :orderNumber, shopify_order_status = :status, updated_at = NOW() WHERE id = :id