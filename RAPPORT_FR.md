# Rapport de projet – Smart Parking

## 1. Présentation générale
Smart Parking est une solution de gestion de parkings permettant de :
- Recenser plusieurs parkings (nom, adresse, capacité).
- Visualiser et gérer les places (slots) disponibles ou réservées.
- Créer des réservations en mettant à jour l’état des places.
- Envoyer des notifications (email) lors des réservations.

L’architecture est composée de plusieurs services Spring Boot (backend) et d’un nouveau frontal React (SmartParkingFront).

## 2. Architecture applicative
- **parking-service (8081)** :
  - Expose les ressources `parkings` et `slots` via `/api/...`.
  - Sert l’ancienne UI statique et reste la source des données de parkings/places.
  - Port par défaut : `8081`.

- **reservation-service (8082)** :
  - Expose l’endpoint `POST /reservations`.
  - Valide la disponibilité d’une place auprès du parking-service et met à jour son statut (RESERVED/AVAILABLE).
  - Peut appeler notification-service pour envoyer un email (si fourni).
  - Port par défaut : `8082`.

- **notification-service (8083)** :
  - Reçoit `POST /notify/email` pour envoyer un courriel.
  - Port par défaut : `8083`.

- **Front-end React (SmartParkingFront)** :
  - Application Vite/React consommant `parking-service` et `reservation-service`.
  - En développement, Vite proxy les appels :
    - `/api` → `http://localhost:8081`
    - `/reservations` → `http://localhost:8082`

## 3. Fonctionnalités principales
- Sélectionner un parking et afficher ses places avec leur statut.
- Réserver une place (appelle reservation-service qui réserve la place côté parking-service).
- Libérer une place (PATCH sur parking-service).
- Ajouter un parking (nom, adresse, capacité).
- Ajouter une place à un parking donné (location).

## 4. Flux de réservation
1. L’utilisateur choisit un parking et une place disponible dans l’UI React.
2. Le front appelle `POST /reservations` (reservation-service, 8082) avec `slotId`, `parkingId`, `user`, `startTime`, `endTime`.
3. reservation-service vérifie la disponibilité via parking-service puis marque la place en `RESERVED`.
4. (Optionnel) notification-service est appelé pour envoyer un email.

## 5. Pré-requis & lancement
- **Java/Spring Boot** : Maven doit être disponible pour lancer les services.
- **Node.js** : nécessaire pour le front React.

Commandes typiques :
```bash
# Dans SmartParkingSystem
mvn -pl :parking-service spring-boot:run      # 8081
mvn -pl :reservation-service spring-boot:run  # 8082
mvn -pl :notification-service spring-boot:run # 8083 (optionnel pour emails)

# Dans SmartParkingFront
npm install
npm run dev   # Vite sur 5173 avec proxy vers 8081/8082
```

## 6. Configuration et CORS
- `reservation-service` autorise les origines `http://localhost:8081` et `http://localhost:5173` (UI statique ou Vite).
- Si vous changez de port ou de domaine, ajustez le proxy Vite (`SmartParkingFront/vite.config.js`) et/ou le CORS (`reservation-service` CorsConfig).

## 7. Structure des répertoires
- `SmartParkingSystem/`
  - `parking-service/` (API parkings/slots, UI statique historique)
  - `reservation-service/` (réservations, interactions parking + notification)
  - `notification-service/` (emails/SMS mock)
- `SmartParkingFront/` (nouvelle UI React + Vite)

## 8. Points d’attention / bonnes pratiques
- Démarrer parking-service avant reservation-service pour éviter les erreurs de validation.
- Vérifier les ports utilisés (8081/8082/8083) ou adapter les configurations si occupés.
- Pour un déploiement sans proxy Vite, définir des URLs backend explicites dans `src/api.js` côté front.
- L’email n’est envoyé que si `user` contient un `@` et si notification-service est démarré avec des identifiants SMTP valides.

## 9. Évolutions possibles
- Authentification des utilisateurs et rôles (gestionnaire vs client).
- Tableau de bord avec analytics d’occupation.
- WebSockets ou SSE pour actualiser l’état des places en temps réel.
- Internationalisation de l’UI (fr/en) et thèmes.

---
Ce rapport résume l’architecture actuelle, les flux essentiels et les commandes pour exécuter Smart Parking en local.
