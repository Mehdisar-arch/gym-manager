CREATE DATABASE IF NOT EXISTS gym_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gym_manager;

INSERT IGNORE INTO utilisateurs (login, motDePasse, role)
VALUES (
    'admin',
    '$2a$12$RGAcHy1frnu8.TKkXRVhcenu9WBEwz7YNi0hWDH.eM5Ft2BPJAFzG',
    'ADMINISTRATEUR'
  ),
  (
    'reception',
    '$2a$12$IssTcyySvtDOBzOeeusnw.XfBLikAg5DYAG8XyOsBjzU280B9TQo2',
    'RECEPTIONNISTE'
  );

INSERT IGNORE INTO types_abonnement (nom, dureeMois, prix)
VALUES ('Mensuel', 1, 250.00),
  ('Trimestriel', 3, 650.00),
  ('Annuel', 12, 2200.00);

INSERT INTO coachs (nom, prenom, specialite)
SELECT 'Bennani', 'Youssef', 'Fitness / BodyPump'
WHERE NOT EXISTS (
    SELECT 1 FROM coachs WHERE nom = 'Bennani' AND prenom = 'Youssef'
);