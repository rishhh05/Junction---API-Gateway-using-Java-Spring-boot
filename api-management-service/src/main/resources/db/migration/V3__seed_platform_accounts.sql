INSERT INTO
    management_users(username, password, organization_id, role_id,enabled,created_at, updated_at)
SELECT
    'platform-admin',
    '$2b$10$vW9xYza1bCdEfGhIjKlMnOpQrStUvWxYzAbCdEfGhIjKlMnOpQrSt',
    NULL,
    roles.id,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM roles where roles.name = 'PLATFORM_ADMIN';

INSERT INTO
    management_users(username, password, organization_id, role_id,enabled,created_at, updated_at)
SELECT
    'gateway-service',
    '$2b$10$uVwXyZa1bCdEfGhIjKlMnO54dEfGhIjKlMnOpQrStUvWxYzAbCdEf',
    NULL,
    roles.id,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM roles where roles.name = 'GATEWAY_SERVICE';
