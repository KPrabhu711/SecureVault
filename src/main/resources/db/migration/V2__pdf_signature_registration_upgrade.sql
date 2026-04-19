ALTER TABLE institutions ADD COLUMN approval_status VARCHAR(50) NOT NULL DEFAULT 'APPROVED';

ALTER TABLE certificates ADD COLUMN document_file_name VARCHAR(255);
ALTER TABLE certificates ADD COLUMN document_data CLOB;

UPDATE certificates
SET document_file_name = certificate_id || '.pdf'
WHERE document_file_name IS NULL;

UPDATE certificates
SET document_data = ''
WHERE document_data IS NULL;
