INSERT INTO qa_cloud.public.clients
(
    client_system_id,
    created_at,
    name,
    password,
    api_key,
    status,
    storage_path,
    role
)
SELECT
    'super_admin',
    NOW(),
    'Super Admin',
    '$2a$12$I8/leFA2pWiN/23LcX2UveoyCd8HSnK1G.KH9emk159RFAUMEohYu',
    NULL,
    'ACTIVE',
    '\qa-cloud\storage\super-admin',
    'SUPER_ADMIN'
WHERE NOT EXISTS (
    SELECT 1
    FROM qa_cloud.public.clients
    WHERE client_system_id = 'super_admin'
);