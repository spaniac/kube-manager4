-- Change ip_address column from INET to TEXT
-- INET is not natively supported by Hibernate; TEXT stores IP addresses without loss.
ALTER TABLE km_logging.audit_logs ALTER COLUMN ip_address TYPE TEXT USING ip_address::TEXT;
