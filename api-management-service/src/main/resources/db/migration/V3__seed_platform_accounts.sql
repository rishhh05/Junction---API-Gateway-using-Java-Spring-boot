INSERT INTO
    management_users(username, password, organization_id, role_id,enabled,created_at, updated_at)
SELECT
    'platform-admin',
    '$2a$10$qPSIs8IcbYcrRp.zuqF0P.U6uNpididG3F.z2yUhdNsOc3b6lECLW',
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
    '$2a$10$jcm/vXVQHy187NAHg3LwR.md5ULkDkVXJcTzNmFUnx.4KIpwhpyZS',
    NULL,
    roles.id,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM roles where roles.name = 'GATEWAY_SERVICE';
