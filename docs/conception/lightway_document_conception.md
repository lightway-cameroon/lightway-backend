# LightWay Cameroon : document de conception technique
 
| | |
|---|---|
| Projet | Projet tutoré ING 4 SIS : « Un GPS camerounais orienté prévention et sécurité routière » |
| Version | 1.0 (brouillon pour validation) |
| Date | 21 novembre 2026 |
| Périmètre | Gateway GraphQL, service Authentification, service Utilisateurs, bus d'événements, conteneurisation |
 
---
 
## 1. Objectif et périmètre
 
Ce document fixe la conception des composants qui portent l'identité des utilisateurs :
- la **gateway GraphQL**, point d'entrée unique des clients ;
- le service **Authentification** : UT01 Créer un compte, UT02 S'authentifier, UT03 Réinitialiser son mot de passe ;
- le service **Utilisateurs** : UT04 Gérer son profil, UT05 Gérer ses consentements, UT06 Gérer les comptes utilisateurs, UT07 Consulter le journal d'audit ;
- le **bus d'événements** entre ces services ;
- la **conteneurisation** et les deux environnements.
> Avec la décision « l'authentification est un service à part », UT01 à UT03 sortent du service Utilisateurs auquel le cahier d'analyse les rattachait.
 
---
 
## 2. Vue d'ensemble
 
```mermaid
flowchart TB
    M["Application mobile"]
    W["Administration web"]
    P["Reverse proxy TLS (preprod)"]
    G["Gateway GraphQL (NestJS)"]
    AUTH["Authentification (Spring Boot)"]
    USR["Utilisateurs (Spring Boot)"]
    BUS{{"RabbitMQ : bus d'événements"}}
    DBA[("PostgreSQL : base auth")]
    DBU[("PostgreSQL : base utilisateurs")]
 
    M --> P
    W --> P
    P --> G
    G --> AUTH
    G --> USR
    AUTH -- "REST interne" --> USR
    AUTH <--> BUS
    USR <--> BUS
    AUTH --> DBA
    USR --> DBU
```
 
**Principes**
- Les clients ne connaissent que la gateway.
- Chaque service possède **sa base** et ne lit jamais celle d'un autre.
- Les services échangent par **événements** ; le REST interne n'est utilisé que quand une réponse immédiate est indispensable (inscription).
---
 
## 3. Décisions d'architecture
 
| Décision | Raison |
|---|---|
| Microservices, un service par domaine métier | Imposé par le projet ; évolution et travail d'équipe indépendants |
| Authentification séparée des utilisateurs | Isoler les secrets (mots de passe, jetons) des données personnelles |
| Spring Boot pour Authentification et Utilisateurs | Spring Security est le plus mature pour l'authentification ; compétence Java de l'équipe |
| NestJS pour la gateway | Imposé par le cahier des charges (§18) |
| Gateway GraphQL, services internes en REST | Le mobile demande les seuls champs utiles ; la composition reste dans la gateway |
| RabbitMQ pour le bus | Files durables, accusés de réception, nouvelles tentatives, routage par clé |
| PostgreSQL, une base par service | Isolation des données |
| JWT RS256 + refresh token opaque | Les services valident le jeton sans appeler Authentification |
| Clean architecture par module (domain, application, infrastructure) | Cœur métier testable sans framework |
| Docker pour chaque service, Compose pour l'exécution | Mêmes images en dev et en preprod |
| Monodépôt | Un seul endroit pour les contrats, la CI et l'infrastructure |
 
---
 
## 4. Responsabilités et propriété des données
 
| Donnée | Propriétaire | Copie |
|---|---|---|
| Identifiant, e-mail, nom, téléphone, rôle, statut | Utilisateurs | Authentification garde e-mail, rôle et statut, mis à jour par événements |
| Mot de passe haché, tentatives, verrouillage | Authentification | aucune |
| Refresh tokens, jetons de réinitialisation | Authentification | aucune |
| Consentements | Utilisateurs | aucune |
| Journal d'audit | Utilisateurs | aucune |
 
---
 
## 5. Gateway GraphQL
 
### 5.1 Rôle
 
| Rôle | Détail |
|---|---|
| Entrée unique | Le mobile et l'administration web appellent un seul endpoint GraphQL |
| Authentification | Vérifie la signature du JWT avec la clé publique d'Authentification (JWKS, mise en cache) |
| Autorisation grossière | Refuse les opérations réservées aux administrateurs ; **chaque service revérifie** |
| Composition | Appelle les services en REST interne et assemble la réponse |
| Protection | Limite de profondeur et de complexité, limitation de débit, CORS, introspection désactivée en preprod |
| Traçabilité | Crée l'identifiant `X-Correlation-Id` et le propage |
 
La gateway ne contient **aucune logique métier**.
 
### 5.2 Opérations GraphQL
 
| Type | Opération | Accès |
|---|---|---|
| Mutation | `register`, `login`, `refreshToken`, `logout` | public |
| Mutation | `requestPasswordReset`, `confirmPasswordReset` | public |
| Query | `me`, `myConsents` | connecté |
| Mutation | `updateProfile`, `setConsent` | connecté |
| Query | `users`, `user`, `auditLogs` | administrateur |
| Mutation | `suspendUser`, `reactivateUser`, `deleteUser` | administrateur |
 
### 5.3 Traçabilité cas d'utilisation, GraphQL, REST, événements
 
| Cas | GraphQL | REST interne | Événements |
|---|---|---|---|
| UT01 | `register` | Authentification `POST /auth/register`, puis Utilisateurs `POST /internal/users` | `user.created` |
| UT02 | `login`, `refreshToken`, `logout` | Authentification `POST /auth/login`, `/auth/refresh`, `/auth/logout` | `auth.login-succeeded`, `auth.login-failed` |
| UT03 | `requestPasswordReset`, `confirmPasswordReset` | Authentification `POST /auth/password/forgot`, `/auth/password/reset` | `auth.password-reset-requested`, `auth.password-changed` |
| UT04 | `me`, `updateProfile` | Utilisateurs `GET`, `PATCH /users/me` | `user.profile-updated` (facultatif) |
| UT05 | `myConsents`, `setConsent` | Utilisateurs `GET /users/me/consents`, `PUT /users/me/consents/{purpose}` | `consent.changed` |
| UT06 | `users`, `user`, `suspendUser`, `reactivateUser`, `deleteUser` | Utilisateurs `GET /admin/users`, `PATCH /admin/users/{id}/suspend`, `.../reactivate`, `DELETE /admin/users/{id}` | `user.status-changed`, `user.deleted` |
| UT07 | `auditLogs` | Utilisateurs `GET /admin/audit-logs` | aucun (consommateur) |
 
### 5.4 Arborescence
 
```
gateway/
├─ Dockerfile, .dockerignore, package.json
├─ src/
│  ├─ main.ts, app.module.ts
│  ├─ config/                    URLs des services, JWKS, limites
│  ├─ common/
│  │  ├─ auth/                   jwt.guard, roles.guard, roles.decorator,
│  │  │                          current-user.decorator, jwks.service
│  │  ├─ context/                correlation-id.middleware, graphql-context
│  │  ├─ errors/                 error-mapper (erreurs REST vers GraphQL)
│  │  └─ security/               limite de profondeur, complexité, débit
│  ├─ modules/
│  │  ├─ auth/                   auth.resolver, auth.client, dto/
│  │  └─ users/                  users.resolver, admin-users.resolver,
│  │                             consents.resolver, audit.resolver,
│  │                             users.client, users.dataloader, dto/
│  └─ health/
└─ test/
```
 
---
 
## 6. Service Utilisateurs
 
### 6.1 Modules
 
`user` (UT04, UT06, création interne), `consent` (UT05), `audit` (UT07), plus un noyau `shared`.
 
### 6.2 Arborescence
 
```
services/utilisateurs-service/
├─ Dockerfile, .dockerignore, pom.xml
├─ src/main/java/cm/lightway/utilisateurs/
│  ├─ user/
│  │  ├─ domain/
│  │  │  ├─ entities/        User
│  │  │  ├─ valueobjects/    Email, PersonName
│  │  │  ├─ enums/           Role, AccountStatus
│  │  │  ├─ services/        AccountStatusPolicy
│  │  │  ├─ events/          UserCreated, UserProfileUpdated, UserSuspended,
│  │  │  │                   UserReactivated, UserDeleted
│  │  │  ├─ repositories/    UserRepository (interface)
│  │  │  └─ exceptions/      UserNotFound, EmailAlreadyUsed,
│  │  │                      InvalidStatusChange, ForbiddenOperation
│  │  ├─ application/
│  │  │  ├─ usecases/
│  │  │  │  ├─ commands/     createuser, updateprofile, suspenduser,
│  │  │  │  │                reactivateuser, deleteuser
│  │  │  │  └─ queries/      getprofile, listusers, getuserbyid
│  │  │  └─ gateways/        DomainEventPublisher
│  │  └─ infrastructure/
│  │     ├─ api/
│  │     │  ├─ controllers/  UserProfileController, AdminUserController,
│  │     │  │                InternalUserController
│  │     │  ├─ requests/     UpdateProfileRequest, SuspendUserRequest,
│  │     │  │                CreateUserRequest
│  │     │  └─ responses/    UserResponse, UserSummaryResponse, PageResponse
│  │     ├─ persistence/
│  │     │  ├─ entities/     UserPersistenceModel
│  │     │  ├─ repositories/ UserJpaRepository, UserRepositoryImpl
│  │     │  └─ mappers/      UserPersistenceMapper
│  │     ├─ services/
│  │     │  └─ messaging/    RabbitDomainEventPublisher
│  │     └─ configuration/   UserModuleConfiguration
│  ├─ consent/               même découpage
│  │  (entities: Consent · enums: ConsentPurpose · events: ConsentChanged ·
│  │   commands/setconsent · queries/listmyconsents · controller: ConsentController)
│  ├─ audit/                 même découpage
│  │  (entities: AuditEntry · commands/recordauditentry · queries/listauditentries ·
│  │   controller: AuditLogController · services/listeners:
│  │   AuditEventListener, AuthEventsConsumer)
│  └─ shared/
│     ├─ domain/             DomainEvent
│     └─ infrastructure/     security (SecurityConfig, CurrentUser, InternalTokenFilter),
│                            exception (GlobalExceptionHandler),
│                            configuration (RabbitConfig, OpenApiConfig),
│                            logging (CorrelationIdFilter)
├─ src/main/resources/       configuration par profil, migrations de base
└─ src/test/java/            miroir des packages ; test d'architecture
```
 
Les dossiers de la trame deviennent des packages Java sans tiret (`valueobjects`, `usecases`). Chaque cas d'utilisation est un dossier `Action`, `ActionInput`, `ActionOutput`.
 
### 6.3 Règles de dépendance
 
- `infrastructure` → `application` → `domain`, jamais l'inverse.
- `domain` est du Java pur : ni Spring, ni JPA.
- Les cas d'utilisation sont des classes concrètes, sans interface supplémentaire.
- Les modules `user`, `consent` et `audit` ne s'appellent pas entre eux : ils communiquent par événements de domaine.
- Flux : `Request` → `Input` → `Action` → `Output` (données plates, jamais l'entité) → `Response`.
- Un test d'architecture vérifie ces règles à chaque build.
### 6.4 Cas d'utilisation et endpoints
 
| Cas | Type | Use case | Endpoint | Accès |
|---|---|---|---|---|
| UT01 (côté identité) | commande | `CreateUser` | `POST /internal/users` | service Authentification |
| Annulation d'UT01 | commande | `DeleteUser` | `DELETE /internal/users/{id}` | service Authentification |
| UT04 | requête | `GetProfile` | `GET /users/me` | connecté |
| UT04 | commande | `UpdateProfile` | `PATCH /users/me` | connecté |
| UT05 | requête | `ListMyConsents` | `GET /users/me/consents` | conducteur |
| UT05 | commande | `SetConsent` | `PUT /users/me/consents/{purpose}` | conducteur |
| UT06 | requête | `ListUsers`, `GetUserById` | `GET /admin/users`, `GET /admin/users/{id}` | administrateur |
| UT06 | commande | `SuspendUser`, `ReactivateUser`, `DeleteUser` | `PATCH /admin/users/{id}/suspend`, `.../reactivate`, `DELETE /admin/users/{id}` | administrateur |
| UT07 | requête | `ListAuditEntries` | `GET /admin/audit-logs` | administrateur |
| UT07 (écriture) | commande | `RecordAuditEntry` | aucun : déclenché par les événements | interne |
 
### 6.5 Règles métier
 
- E-mail unique, insensible à la casse ; **non modifiable en v1**.
- Rôles : `CONDUCTEUR`, `ADMINISTRATEUR`.
- Statuts : `ACTIF` ⇄ `SUSPENDU` ; `ACTIF` ou `SUSPENDU` → `SUPPRIME`. La suppression est irréversible : la ligne est conservée, mais nom, e-mail et téléphone sont anonymisés (§21 du cahier des charges).
- Un administrateur ne peut pas se suspendre ni se supprimer lui-même.
- Consentements : historique en ajout seulement ; état courant = dernière décision par finalité, avec la version du texte.
- Finalités : `LOCALISATION_ARRIERE_PLAN`, `STATISTIQUES_ANONYMES`, `PARTAGE_SCORE_ENTREPRISE`.
### 6.6 Données (base `utilisateurs`)
 
| Table | Contenu |
|---|---|
| `users` | identifiant, e-mail unique, nom, téléphone, rôle, statut, motif de suspension, dates de création, de modification et de suppression |
| `consents` | utilisateur, finalité, accepté ou non, version du texte, date de la décision |
| `audit_logs` | auteur, rôle de l'auteur, action, type et identifiant de la cible, détails, adresse IP, date |
 
---
 
## 7. Service Authentification
 
### 7.1 Modules
 
`account` (identifiants, inscription, synchronisation des statuts), `session` (connexion, jetons, clés publiques), `passwordreset`, plus un noyau `shared`.
 
### 7.2 Arborescence
 
```
services/auth-service/
├─ Dockerfile, .dockerignore, pom.xml
├─ src/main/java/cm/lightway/auth/
│  ├─ account/
│  │  ├─ domain/
│  │  │  ├─ entities/        Credential
│  │  │  ├─ valueobjects/    Email, PasswordHash
│  │  │  ├─ enums/           Role, AccountStatus
│  │  │  ├─ services/        PasswordPolicy
│  │  │  ├─ events/          CredentialCreated
│  │  │  ├─ repositories/    CredentialRepository
│  │  │  └─ exceptions/      WeakPassword, EmailAlreadyUsed, InvalidCredentials,
│  │  │                      AccountLocked, AccountSuspended
│  │  ├─ application/
│  │  │  ├─ usecases/commands/   register, syncaccountstatus, deletecredential
│  │  │  └─ gateways/            UserDirectory, PasswordHasher, DomainEventPublisher
│  │  └─ infrastructure/
│  │     ├─ api/                 controllers/RegistrationController, requests, responses
│  │     ├─ persistence/         entities, repositories, mappers
│  │     ├─ services/
│  │     │  ├─ http/             UserDirectoryHttpClient (REST interne)
│  │     │  ├─ security/         BcryptPasswordHasher
│  │     │  ├─ messaging/        RabbitDomainEventPublisher, UserEventsConsumer
│  │     │  └─ bootstrap/        AdminBootstrapRunner
│  │     └─ configuration/
│  ├─ session/
│  │  ├─ domain/
│  │  │  ├─ entities/        RefreshToken
│  │  │  ├─ valueobjects/    TokenHash
│  │  │  ├─ events/          LoginSucceeded, LoginFailed
│  │  │  ├─ repositories/    RefreshTokenRepository
│  │  │  └─ exceptions/      InvalidRefreshToken, RefreshTokenReuse
│  │  ├─ application/
│  │  │  ├─ usecases/
│  │  │  │  ├─ commands/     login, refreshtoken, logout, revokeusersessions
│  │  │  │  └─ queries/      getpublickeys
│  │  │  └─ gateways/        TokenIssuer, DomainEventPublisher
│  │  └─ infrastructure/
│  │     ├─ api/             controllers/SessionController, JwksController,
│  │     │                   requests, responses
│  │     ├─ persistence/
│  │     ├─ services/        security (JwtTokenIssuer, KeyProvider),
│  │     │                   messaging (RabbitDomainEventPublisher)
│  │     └─ configuration/
│  ├─ passwordreset/
│  │  ├─ domain/             entities/PasswordResetToken, events/PasswordResetRequested,
│  │  │                      events/PasswordChanged, repositories, exceptions
│  │  ├─ application/
│  │  │  ├─ usecases/commands/   requestpasswordreset, confirmpasswordreset
│  │  │  └─ gateways/            EmailSender
│  │  └─ infrastructure/
│  │     ├─ api/controllers/     PasswordResetController
│  │     ├─ persistence/
│  │     └─ services/mail/       SmtpEmailSender
│  └─ shared/
│     ├─ domain/             DomainEvent
│     └─ infrastructure/     security (SecurityConfig, RateLimitFilter, InternalTokenFilter),
│                            exception (GlobalExceptionHandler),
│                            configuration (RabbitConfig, OpenApiConfig),
│                            logging (CorrelationIdFilter)
├─ src/main/resources/       configuration par profil, modèles d'e-mail, migrations de base
└─ src/test/java/            miroir des packages ; test d'architecture
```
 
Mêmes règles de dépendance que le service Utilisateurs (section 6.3).
 
### 7.3 Cas d'utilisation et endpoints
 
| Cas | Use case | Endpoint | Accès |
|---|---|---|---|
| UT01 | `Register` | `POST /auth/register` | public |
| UT02 | `Login` | `POST /auth/login` | public |
| UT02 | `RefreshToken` | `POST /auth/refresh` | public (jeton de renouvellement) |
| UT02 | `Logout` | `POST /auth/logout` | public (jeton de renouvellement) |
| UT03 | `RequestPasswordReset` | `POST /auth/password/forgot` | public |
| UT03 | `ConfirmPasswordReset` | `POST /auth/password/reset` | public (jeton à usage unique) |
| Clés publiques | `GetPublicKeys` | `GET /.well-known/jwks.json` | public |
| Événements | `SyncAccountStatus`, `RevokeUserSessions`, `DeleteCredential` | aucun : déclenchés par `user.status-changed`, `user.deleted` | interne |
 
### 7.4 Jetons et protection des identifiants
 
| Élément | Choix |
|---|---|
| Jeton d'accès | JWT signé RS256, durée 15 minutes ; claims : `sub`, `role`, `iat`, `exp`, `jti`, `iss`, `aud` |
| Clés | Paire RSA ; clé publique diffusée sur l'endpoint JWKS avec un `kid` pour la rotation |
| Jeton de renouvellement | Chaîne aléatoire opaque, durée 14 jours, **stockée hachée**, à usage unique (rotation à chaque usage) |
| Réutilisation détectée | Toute la famille de jetons est révoquée |
| Mot de passe | BCrypt (coût 12) ; longueur minimale 10, mots de passe courants refusés |
| Force brute | Limitation par adresse et par compte ; verrouillage temporaire après 5 échecs |
| Mot de passe oublié | Réponse **toujours identique** que l'e-mail existe ou non ; jeton à usage unique, valable 30 minutes, stocké haché |
| Après changement de mot de passe | Toutes les sessions sont révoquées |
 
### 7.5 Flux d'inscription (UT01)
 
```mermaid
sequenceDiagram
    autonumber
    participant C as Mobile
    participant G as Gateway GraphQL
    participant A as Authentification
    participant U as Utilisateurs
    participant B as RabbitMQ
 
    C->>G: register(email, name, password)
    G->>A: POST /auth/register
    A->>A: vérifier la politique de mot de passe
    A->>U: POST /internal/users (jeton de service)
    U-->>A: 201 userId
    U->>B: user.created
    A->>A: enregistrer les identifiants (mot de passe haché)
    A->>A: émettre access token et refresh token
    A-->>G: tokens
    G-->>C: AuthPayload
    Note over A,U: Si l'enregistrement échoue, Authentification supprime le profil créé (DELETE /internal/users/id)
```
 
### 7.6 Flux de suspension d'un compte (UT06)
 
```mermaid
sequenceDiagram
    autonumber
    participant AD as Admin web
    participant G as Gateway GraphQL
    participant U as Utilisateurs
    participant B as RabbitMQ
    participant A as Authentification
 
    AD->>G: suspendUser(id, reason)
    G->>U: PATCH /admin/users/id/suspend
    U->>U: suspendre le compte, écrire l'audit
    U-->>G: 200
    U->>B: user.status-changed
    B->>A: user.status-changed
    A->>A: statut SUSPENDU, révoquer les refresh tokens
    Note over A: Connexion refusée, le jeton d'accès expire au plus tard en 15 minutes
```
 
### 7.7 Données (base `auth`)
 
| Table | Contenu |
|---|---|
| `credentials` | identifiant utilisateur (clé), e-mail unique, mot de passe haché, rôle, statut, échecs consécutifs, verrouillé jusqu'à, dates |
| `refresh_tokens` | identifiant, utilisateur, famille, empreinte du jeton, expiration, date d'utilisation, date de révocation |
| `password_reset_tokens` | identifiant, utilisateur, empreinte du jeton, expiration, date d'utilisation |
 
Rôle et statut sont des **copies** : elles viennent de la création du compte et des événements d'Utilisateurs. La connexion n'appelle donc pas Utilisateurs.
 
---
 
## 8. Bus d'événements
 
### 8.1 Topologie (RabbitMQ)
 
| Élément | Choix |
|---|---|
| Échange | Un échange de type *topic* nommé `lightway.events` |
| Clés de routage | `<domaine>.<événement>` (`user.created`, `auth.login-failed`...) |
| Files | Une file durable **par service consommateur** (`auth.user-events`, `utilisateurs.auth-events`...) |
| Accusé de réception | Manuel : acquitté seulement après traitement réussi |
| Échecs | Nouvelles tentatives avec délai, puis file des messages morts à surveiller |
 
### 8.2 Enveloppe commune
 
```json
{
  "eventId": "6f1c1c1e-3d0b-4a53-9c35-0e2e1d3a9b11",
  "type": "user.status-changed",
  "version": 1,
  "occurredAt": "2026-11-21T09:15:32Z",
  "correlationId": "c0a8e2f4-7b69-4ae2-9a3e-52f3c1a21d90",
  "producer": "utilisateurs-service",
  "data": {
    "userId": "b6d5...",
    "oldStatus": "ACTIF",
    "newStatus": "SUSPENDU",
    "actorId": "a1f0...",
    "reason": "Faux signalements répétés"
  }
}
```
 
Données **minimales** (identifiants, pas de profil complet). Aucun mot de passe ni jeton ne circule dans un événement.
 
### 8.3 Catalogue des événements
 
| Événement | Producteur | Consommateurs | Effet |
|---|---|---|---|
| `user.created` | Utilisateurs | Audit (Utilisateurs) | Tracer la création |
| `user.status-changed` | Utilisateurs | Authentification, Audit | Bloquer ou rétablir la connexion, révoquer les sessions |
| `user.deleted` | Utilisateurs | Authentification, Audit | Supprimer les identifiants et les jetons |
| `user.profile-updated` (facultatif) | Utilisateurs | Audit | Tracer la modification |
| `consent.changed` | Utilisateurs | Audit | Tracer le consentement donné ou retiré |
| `auth.login-succeeded` | Authentification | Audit (Utilisateurs) | Journal d'audit |
| `auth.login-failed` | Authentification | Audit (Utilisateurs) | Journal d'audit ; e-mail **haché**, jamais en clair |
| `auth.password-reset-requested` | Authentification | Audit (Utilisateurs) | Journal d'audit |
| `auth.password-changed` | Authentification | Audit (Utilisateurs) | Journal d'audit |
 
### 8.4 Règles de fiabilité
 
- **Publier après le commit** : jamais d'annonce d'un changement annulé.
- **Consommateurs idempotents** : un événement reçu deux fois ne casse rien (identifiants d'événements traités conservés).
- **Ordre** : seul l'ordre par entité compte ; comparer `occurredAt` avant d'écraser un état.
- **Versionnage** : le champ `version` ; on ajoute des champs, on n'en retire pas. Les schémas sont versionnés dans le dépôt et revus à chaque fusion.
- **Corrélation** : le `correlationId` de la requête d'origine est copié dans l'événement et dans les journaux.
- **Motif *outbox*** (écrire l'événement dans la base dans la même transaction, puis le publier) : prévu à l'étape 6 du plan.
### 8.5 Événements internes à un service
 
Chaque service publie d'abord ses événements de domaine **dans le processus** (le module `audit` écoute ceux du module `user`), puis une seconde implémentation les traduit en événements d'intégration pour RabbitMQ. Le code métier ne connaît que l'interface `DomainEventPublisher`.
 
---
 
## 9. Communication synchrone : Authentification vers Utilisateurs
 
| Sujet | Choix |
|---|---|
| Usage | Inscription (création du profil) et annulation si l'inscription échoue |
| Protocole | REST sur le réseau interne ; routes `/internal/**` jamais exposées par la gateway |
| Authentification entre services | En-tête `X-Internal-Token` (secret partagé hors dépôt, renouvelable) |
| Délais et reprises | Délais explicites de 2 secondes ; une seule reprise, seulement pour les opérations idempotentes |
| Coupe-circuit | Si Utilisateurs ne répond plus, l'inscription échoue vite avec un message clair |
| Cohérence | Saga à compensation : si l'enregistrement du mot de passe échoue, Authentification supprime le profil créé |
 
---
 
## 10. Données
 
| Service | Base | Migrations |
|---|---|---|
| Authentification | `auth` | versionnées, exécutées au démarrage du service |
| Utilisateurs | `utilisateurs` | versionnées, exécutées au démarrage du service |
 
- Une base et **un utilisateur PostgreSQL par service**, avec des mots de passe distincts.
- Aucune requête ni jointure entre bases : références par identifiant, copies par événements.
- Identifiants en UUID ; dates en UTC ; tables et colonnes en `snake_case`.
- Une seule instance PostgreSQL en dev comme en preprod, avec deux bases.
- Suppression d'un compte : anonymisation, pas de suppression physique.
- Sauvegarde planifiée en preprod, avec un test de restauration par phase.
---
 
## 11. Conteneurisation
 
### 11.1 Images
 
| Image | Origine | Remarques |
|---|---|---|
| `auth-service`, `utilisateurs-service` | construite à partir du `Dockerfile` du service | Construction en deux étapes (compilation, puis exécution seule), utilisateur non root, test de santé |
| `gateway` | construite à partir du `Dockerfile` de la gateway | Même principe, sans les outils de compilation |
| PostgreSQL, RabbitMQ, reverse proxy | images publiques | Rien à construire |
 
Chaque service a un `.dockerignore`. Les images sont **identiques en dev et en preprod** : seule la configuration (variables d'environnement) change. Aucun secret n'est copié dans une image.
 
### 11.2 Conteneurs de la pile
 
| Conteneur | Ports publiés en dev | Dépend de | Mémoire maximale |
|---|---|---|---|
| `postgres` | 5432 | aucun | 512 Mo |
| `rabbitmq` | 5672, 15672 (interface) | aucun | 400 Mo |
| `auth` | 8081 | postgres, rabbitmq | 512 Mo |
| `utilisateurs` | 8082 | postgres, rabbitmq | 512 Mo |
| `gateway` | 4000 | auth, utilisateurs | 256 Mo |
 
- `postgres` et `rabbitmq` démarrent toujours ; `auth`, `utilisateurs` et `gateway` ont chacun un **profil** pour les lancer séparément ou ensemble.
- Chaque conteneur applicatif attend la **santé** de ses dépendances avant de démarrer.
- Les données PostgreSQL sont dans un volume nommé.
- En preprod, aucun port interne n'est publié : seul le reverse proxy écoute (80 et 443).
### 11.3 Variables d'environnement
 
| Variable | Service | Rôle |
|---|---|---|
| `SPRING_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Auth, Utilisateurs | Connexion à leur base |
| `SPRING_RABBITMQ_HOST` | Auth, Utilisateurs | Adresse du bus |
| `APP_INTERNAL_TOKEN` | Auth, Utilisateurs | Jeton des appels internes |
| `APP_JWT_PRIVATE_KEY_FILE` | Auth | Clé privée de signature |
| `APP_USERS_BASE_URL` | Auth | Adresse interne d'Utilisateurs |
| `APP_JWKS_URL` | Utilisateurs | Adresse des clés publiques |
| `AUTH_URL`, `USERS_URL`, `JWKS_URL` | Gateway | Adresses internes |
| `GRAPHQL_INTROSPECTION` | Gateway | Introspection du schéma (active en dev seulement) |
| `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_PASSWORD` | Auth | Création du premier administrateur (une seule fois) |
| `SMTP_HOST`, `SMTP_USER`, `SMTP_PASSWORD` | Auth | Envoi des e-mails de réinitialisation |
 
Secrets (mots de passe de base, jeton interne, clé privée JWT, SMTP) : fichiers hors dépôt, jamais dans une image ni dans Git.
 
### 11.4 Exécution locale sur une machine modeste
 
La pile complète demande environ 3 à 5 Go de RAM. Sur un poste limité :
1. Lancer **seulement l'infrastructure** (PostgreSQL et RabbitMQ) dans Docker.
2. Lancer en direct depuis l'IDE les services sur lesquels on travaille, et les tester avec Postman ou Bruno sans gateway.
3. Limiter la mémoire de la JVM ; plafonner WSL sous Windows.
4. Monter la pile complète (images construites) seulement pour valider l'intégration, ou sur la machine d'un coéquipier, une VM ou la CI.
5. Les tests qui utilisent des conteneurs jetables (Testcontainers) tournent en CI.
---
 
## 12. Environnements dev et preprod
 
### 12.1 Comparaison des environnements
 
| | dev | preprod |
|---|---|---|
| Rôle | Développement et tests quotidiens | Validation avant livraison ; mêmes images et même topologie que la cible finale |
| Où | Poste du développeur (mode léger ou pile complète) | Serveur (VM) |
| Accès | Ports publiés, sans HTTPS | Reverse proxy avec HTTPS ; seul point d'entrée |
| GraphQL | Introspection active | Introspection désactivée |
| Données | Données de démonstration | Données de test, jamais de données réelles |
| Secrets | Valeurs de développement | Secrets propres à la preprod, distincts de ceux du dev |
| Journaux | Détaillés | Niveau normal, format structuré |
| Déploiement | Manuel, en local | Par la CI après fusion sur la branche principale |
 
### 12.2 Pipeline CI
 
| Étape | Action | Déclencheur |
|---|---|---|
| Tests | Tests unitaires, test d'architecture, tests de l'API | Chaque commit |
| Images | Construction des images des services modifiés, envoi dans le registre avec le numéro de commit | Fusion sur la branche principale |
| Déploiement preprod | Récupération des nouvelles images et redémarrage de la pile sur le serveur | Manuel après vérification |
| Vérification | Scénarios de bout en bout (section 16) | Après chaque déploiement preprod |
 
Les migrations de base sont **rétrocompatibles** (ajouter avant de retirer) et un service est redémarré à la fois.
 
---
 
## 13. Sécurité
 
| Domaine | Mesure |
|---|---|
| Transport | HTTPS en preprod ; services sur réseau interne isolé |
| Authentification | Voir la section 7.4 |
| Autorisation | Rôles `CONDUCTEUR` et `ADMINISTRATEUR`, vérifiés par la gateway **et** par chaque service |
| Appels internes | Jeton de service ; routes `/internal/**` non routées par la gateway |
| Entrées | Validation sur toutes les requêtes ; GraphQL : limite de profondeur et de complexité |
| Abus | Limitation de débit à la gateway, sur la connexion et sur « mot de passe oublié » |
| Données personnelles | Données minimales dans les événements ; anonymisation à la suppression ; aucun mot de passe ni jeton dans les journaux |
| Consentement | Finalité, version du texte et date conservées pour chaque décision |
| Audit | Journal des opérations sensibles : suspension, suppression, consentements, connexions |
| Conformité | Validation juridique de la collecte de localisation (§21 du cahier des charges), à planifier avant toute mise en production |
| Mobile | Jetons dans le stockage sécurisé du téléphone ; l'application doit rester utilisable **hors connexion** avec un jeton d'accès expiré, le renouvellement se faisant au retour du réseau |
 
---
 
## 14. Observabilité
 
| Besoin | Mise en œuvre |
|---|---|
| Journaux | Format JSON, sortie standard, niveau configurable |
| Corrélation | `X-Correlation-Id` créé par la gateway, propagé aux appels REST, aux événements et aux journaux |
| Santé | Endpoint de santé par service, utilisé par les conteneurs |
| Métriques | Métriques techniques exposées en interne |
| Files | Interface RabbitMQ pour surveiller la profondeur des files et les messages morts |
 
---
 
## 15. Conventions d'API et erreurs
 
- REST interne : JSON, dates ISO 8601 en UTC, identifiants UUID, pagination par numéro de page et taille.
- Erreurs au format *Problem Details* (type, titre, statut, code, détail, `correlationId`).
- Dans GraphQL, la gateway convertit chaque erreur en code stable :
| Code | Signification |
|---|---|
| `UNAUTHENTICATED` | Jeton absent, invalide ou expiré |
| `FORBIDDEN` | Rôle insuffisant, compte suspendu |
| `NOT_FOUND` | Ressource introuvable |
| `CONFLICT` | E-mail déjà utilisé, changement de statut invalide |
| `VALIDATION_FAILED` | Données invalides, avec la liste des champs |
| `RATE_LIMITED` | Trop de tentatives |
| `INTERNAL` | Erreur serveur, sans détail technique |
 
- Les services renvoient des **codes**, pas des textes : la traduction (français, anglais) se fait côté client.
- Conventions de code : Java en PascalCase avec packages en minuscules ; TypeScript en kebab-case ; une branche par fonctionnalité, revue par un coéquipier avant fusion.
---
 
## 16. Stratégie de tests
 
| Niveau | Cible | Où |
|---|---|---|
| Unitaires | Entités et cas d'utilisation avec de faux dépôts en mémoire | local |
| Architecture | Règles de dépendance de la clean architecture | local |
| Adaptateurs | Base de données, publication et consommation RabbitMQ | CI |
| API | Contrôleurs, sécurité, format des erreurs | local |
| Contrats | Schémas d'événements, schéma GraphQL | CI |
| Bout en bout | Scénarios ci-dessous sur la pile complète | preprod |
 
**Scénarios de bout en bout**
1. Inscription, connexion, lecture de `me`.
2. Mauvais mot de passe répété : verrouillage après 5 échecs.
3. Renouvellement du jeton, puis réutilisation de l'ancien jeton : la famille est révoquée.
4. Suspension par un administrateur : connexion refusée, sessions révoquées.
5. Mot de passe oublié : jeton à usage unique, expiration, sessions révoquées.
6. Retrait d'un consentement : événement publié, entrée d'audit créée.
---
 
## 17. Plan de réalisation
 
| Étape | Contenu | Résultat vérifiable |
|---|---|---|
| 0. Fondations | Dépôt, infrastructure (PostgreSQL, RabbitMQ), pipeline CI | L'infrastructure démarre ; la CI s'exécute |
| 1. Authentification et gateway minimale | `Register`, `Login`, clés publiques ; `register` et `login` dans la gateway | Inscription et connexion en GraphQL, jeton valide |
| 2. Utilisateurs : profil | `CreateUser`, `GetProfile`, `UpdateProfile` ; vérification du JWT | `me` et `updateProfile` depuis la gateway |
| 3. Administration et audit | `ListUsers`, `SuspendUser`, `ReactivateUser`, `DeleteUser`, `RecordAuditEntry`, `ListAuditEntries` | Une suspension apparaît dans le journal d'audit |
| 4. Événements | Publication et consommation RabbitMQ, synchronisation Authentification et Utilisateurs | La suspension bloque la connexion sans appel direct |
| 5. Mot de passe et consentements | `RequestPasswordReset`, `ConfirmPasswordReset`, `ListMyConsents`, `SetConsent` | Scénarios 5 et 6 |
| 6. Durcissement et preprod | Limitation de débit, verrouillage, outbox, images, déploiement preprod | Pile complète déployée et validée en preprod |
 
Un cas d'utilisation est **terminé** quand : code relu, tests unitaires et d'architecture verts, endpoint et opération GraphQL exposés, scénario de bout en bout passé, traçabilité (section 5.3) à jour.
 
---
 
## 18. Risques et points ouverts
 
| # | Sujet | Question ou risque | Proposition |
|---|---|---|---|
| 1 | GraphQL | « Graphe » lu comme GraphQL | Si faux, la gateway devient un routeur REST ; les services ne changent pas |
| 2 | Framework d'Authentification | Spring Boot supposé | Sans impact sur les autres composants : seul le contrat REST compte |
| 3 | Environnement dev | Poste local seulement, ou aussi un serveur partagé ? | À préciser ; le document suppose le poste local |
| 4 | Premier administrateur | Le cahier des charges ne dit pas qui le crée | Programme d'amorçage piloté par variables d'environnement ; plus tard, invitation par un administrateur |
| 5 | Saga d'inscription | Un profil orphelin reste possible si l'annulation échoue | Tâche de rapprochement périodique |
| 6 | Événements perdus | Un statut non synchronisé laisse un compte suspendu connecté | Outbox, jetons d'accès courts (15 minutes), rapprochement périodique |
| 7 | Clé privée JWT | Perte ou fuite | Sauvegarde sécurisée, rotation par `kid`, accès restreint |
| 8 | Poste de développement limité | Pile complète trop lourde | Mode léger (section 11.4) |
| 9 | Hébergement de la preprod | AWS, Google Cloud, Azure ou local : non décidé | Décision selon le budget |
| 10 | Conformité | Validation juridique de la collecte de localisation | À planifier avant toute mise en production |
 
---
 
## 19. À ne pas oublier
 
- Fichiers `.dockerignore` et `.gitignore` (secrets, dossiers de compilation).
- Tests de santé et limites de mémoire sur chaque conteneur.
- Migrations versionnées : on ne modifie jamais une migration déjà appliquée.
- Nettoyage planifié des jetons de renouvellement et de réinitialisation expirés.
- Texte légal des consentements **versionné**, avec la version stockée à chaque décision.
- Modèle d'e-mail de réinitialisation en français et en anglais.
- Tolérance de quelques secondes de dérive d'horloge pour la validation des JWT.
- Collection Postman ou Bruno et jeu de données de démonstration dans le dépôt.
- Procédure de rotation des secrets et test de restauration des sauvegardes en preprod.
 