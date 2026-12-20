# GymManager

Application desktop Java 17 / Maven / JPA (Hibernate) / MySQL / JavaFX pour la gestion d'une salle de sport.

## Architecture
- `com.gym.model` & `com.gym.exception` : entités JPA, énumérations et exceptions métier
- `com.gym.dao` : accès JPA (`UtilisateurDAO`, `MembreDAO`, `AbonnementDAO`, `TypeAbonnementDAO`, `PaiementDAO`, `CoachDAO`, `SeanceDAO`, `InscriptionDAO`) et JDBC natif (`StatistiquesJdbcDAO`)
- `com.gym.service` : logique métier (`AuthService`, `MembreService`, `AbonnementService`, `PaiementService`, `SeanceService`, `StatsService`, `ExportJsonService`)
- `com.gym.thread` : traitements en arrière-plan
- `com.gym.controller` & `src/main/resources/fxml` : interface JavaFX (`MainApp`, `LoginController`, `DashboardController`, `MembresController`)

## Démarrage rapide
1. Démarrer MySQL sur le port `3306` et exécuter `src/main/resources/sql/seed.sql` (en remplaçant les hashes BCrypt par ceux générés via `PasswordUtil.hashPassword(...)`).
2. Lancer les tests unitaires :
   ```powershell
   mvn clean test