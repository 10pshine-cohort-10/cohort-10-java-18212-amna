CREATE UNIQUE INDEX UX_app_users_email
ON app_users(email)
WHERE email IS NOT NULL;

CREATE UNIQUE INDEX UX_app_users_phone
ON app_users(phone)
WHERE phone IS NOT NULL;