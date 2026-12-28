# LightWay — Gateway GraphQL (Spring Boot)

Point d'entrée unique des clients. Sans base de données : elle vérifie le jeton JWT, traduit GraphQL → REST
vers les services Authentification et Utilisateurs découverts via Eureka, et renvoie des codes d'erreur stables.

## Lancer
```bash
mvn spring-boot:run          # http://localhost:4000/graphql   (variables : voir .env.example)
mvn test
docker build -t lightway-gateway .
```
Java 21, Spring Boot 4.0.x, Spring Cloud 2025.1.x. La gateway s'enregistre dans Eureka et utilise le load balancer
Spring Cloud pour résoudre `auth-service`, `utilisateurs-service` et `navigation-service` (ainsi que l'URL JWKS).

Configurer `EUREKA_SERVER_URL` vers le serveur Eureka. `AUTH_URL`, `USERS_URL`, `NAVIGATION_URL` et `JWKS_URL` acceptent aussi des URL
directes pour le développement local ou les déploiements sans découverte.

## Structure
- `resources/graphql/schema.graphqls` : le contrat GraphQL (schéma d'abord), à copier dans `contracts/graphql/`.
- `config/` : sécurité JWT (JWKS, claim `role`), CORS, limites de profondeur/complexité, clients REST (délai 2 s).
- `common/` : X-Correlation-Id, conversion des erreurs en codes (`UNAUTHENTICATED`, `FORBIDDEN`, `NOT_FOUND`,
  `CONFLICT`, `VALIDATION_FAILED`, `RATE_LIMITED`, `SERVICE_UNAVAILABLE`, `INTERNAL`).
- `auth/` et `users/` : un contrôleur par service, sans logique métier.

Règles : tout est protégé par `@PreAuthorize` ; `register`, `login`, `refreshToken`, mot de passe oublié/réinitialisation sont publics.
Les routes `/internal/**` des services ne sont jamais appelées. Le code métier du service est dans `extensions.reason`.

## Contrats REST
**Utilisateurs** : aligné sur le code de `utilisateurs-service` (contrôleurs, réponses, Problem Details).
Pages `{content,page,size,totalElements,totalPages}` ; filtres admin `status`, `email` ; consentements réservés au rôle
CONDUCTEUR ; `DELETE /admin/users/{id}` renvoie le compte. Erreurs : `code` métier (→ `extensions.reason`) et `errors[{field,message}]`.

**Authentification** : le service n'est pas encore codé, ce contrat est **supposé** :
`POST /auth/register|login|refresh|logout`, `/auth/password/forgot|reset` → `{accessToken, refreshToken, expiresIn}` ;
JWKS sur `JWKS_URL`, claims `iss`, `aud`, `sub`, `role`. À ajuster dès que le service existe.
Attention : `utilisateurs-service` ne vérifie ni `iss` ni `aud`, la gateway si : les jetons de l'Auth doivent les contenir.

**Navigation** : les opérations conducteur (`myTrips`, `trip`, `myTripPoints`, destinations et cycle de synchronisation)
requièrent `CONDUCTEUR`. `adminTrips` et `adminTrip` requièrent `ADMINISTRATEUR`. La gateway transmet le bearer token
à `navigation-service`; les points sont acceptés par lots de 200 maximum, avec la séquence et les mesures optionnelles.

## Volontairement absent (à ajouter quand le besoin apparaît)
Limitation de débit (login), disjoncteur/retry (Resilience4j), DataLoader, services Référentiel/Signalements/Alertes.
