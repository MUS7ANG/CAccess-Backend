INSERT INTO qa_cloud.public.users (username, password, role, status, client_id)
SELECT
    'super_admin',
    '$2a$12$uVPcxvsHZW73Ngr5m42whusmMiD36I8AtHUJPc2OLUJSBM67VnP3q',
    'SUPER_ADMIN',
    'ACTIVE',
    c.id
FROM qa_cloud.public.clients c
WHERE c.client_system_id = 'super_admin'
  AND NOT EXISTS (
    SELECT 1 FROM qa_cloud.public.users u WHERE u.username = 'super_admin'
);
