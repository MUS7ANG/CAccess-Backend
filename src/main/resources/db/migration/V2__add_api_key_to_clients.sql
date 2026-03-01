ALTER TABLE qa_cloud.public.clients 
ADD COLUMN api_key VARCHAR(255) UNIQUE;

CREATE INDEX idx_clients_api_key ON qa_cloud.public.clients(api_key);