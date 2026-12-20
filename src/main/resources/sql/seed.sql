CREATE DATABASE IF NOT EXISTS gym_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gym_manager;
-- Remplacer les hashes BCrypt ci-dessous par des hashes générés via PasswordUtil.hashPassword(...)
INSERT IGNORE INTO utilisateurs (login, mot_de_passe, role)
VALUES (
        'admin',
        '$2a$12$REMPLACER_PAR_HASH_BCRYPT_ADMIN',
        'ADMINISTRATEUR'
    ),
    (
        'reception',
        '$2a$12$REMPLACER_PAR_HASH_BCRYPT_RECEPTION',
        'RECEPTIONNISTE'
    );
INSERT IGNORE INTO types_abonnement (nom, duree_mois, prix)
VALUES ('Mensuel', 1, 250.00),
    ('Trimestriel', 3, 650.00),
    ('Annuel', 12, 2200.00);