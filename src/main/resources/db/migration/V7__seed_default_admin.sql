insert into users (
    username,
    email,
    password_hash,
    full_name,
    role,
    created_by,
    updated_by
) values (
    'admin',
    'admin@testunictive.local',
    '$2a$10$7EqJtq98hPqEX7fNZaFWoOHi6bYfA8qxEtp5uWZLxEhlBbXjg5e1K',
    'System Administrator',
    'ADMIN',
    'system',
    'system'
);
