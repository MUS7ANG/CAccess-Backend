ALTER TABLE client_access_logs
ADD COLUMN IF NOT EXISTS user_id BIGINT,
ADD COLUMN IF NOT EXISTS username VARCHAR(255),
ADD COLUMN IF NOT EXISTS resource VARCHAR(500);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_client_access_logs_user_id'
    ) THEN
        ALTER TABLE client_access_logs 
        ADD CONSTRAINT fk_client_access_logs_user_id 
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL;
    END IF;
END $$;

-- Создание индексов для оптимизации
CREATE INDEX IF NOT EXISTS idx_client_access_logs_client_id ON client_access_logs(client_id);
CREATE INDEX IF NOT EXISTS idx_client_access_logs_user_id ON client_access_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_client_access_logs_action ON client_access_logs(action);
CREATE INDEX IF NOT EXISTS idx_client_access_logs_created_at ON client_access_logs(created_at);
CREATE INDEX IF NOT EXISTS idx_client_access_logs_success ON client_access_logs(success);