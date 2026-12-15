-- Demo users. The sample data is part of the migrations, so every environment starts with it.
-- Password of every demo user: "password" (BCrypt hash; the {bcrypt} prefix is read by
-- Spring Security's DelegatingPasswordEncoder).

insert into user_account (email, password_hash, role, display_name) values
    ('admin@gep.example',    '{bcrypt}$2a$10$t22K1Jx4XC6KTDF7w/FK2OC4z.qqAU74cItbJWUORPCKV86e7N5dm', 'ADMIN',    'Laura Gómez'),
    ('manager@gep.example',  '{bcrypt}$2a$10$t22K1Jx4XC6KTDF7w/FK2OC4z.qqAU74cItbJWUORPCKV86e7N5dm', 'MANAGER',  'Carlos Ruiz'),
    ('employee@gep.example', '{bcrypt}$2a$10$t22K1Jx4XC6KTDF7w/FK2OC4z.qqAU74cItbJWUORPCKV86e7N5dm', 'EMPLOYEE', 'Marta López');
