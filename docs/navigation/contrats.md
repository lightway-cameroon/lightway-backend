# Contrats du module Navigation

Première rédaction pour L1 (24 décembre 2026), à partir du backlog du module. Les valeurs chiffrées sont des valeurs initiales : elles sont validées à l'atelier, puis figées.

Les identifiants du code (champs, classes, tables) sont en anglais. La documentation et les messages restent en français.

## 1. Méthode

- Un atelier de 45 minutes (Sonia, Michel, Nel) valide ou corrige les décisions D1 à D9 et les contrats de la section 4.
- Le résultat est ce fichier, fusionné dans `dev` avant que chacun crée sa branche de travail.
- Après L1, modifier un contrat exige une annonce aux deux autres, une pull request qui ne touche que le contrat, et leur accord.

Critère de sortie de L1 : le service démarre, répond à un contrôle de santé, la CI est verte, les cinq interfaces et ce fichier sont dans `dev`, et chacun a lu et approuvé les contrats des deux autres.

## 2. Livrables de l'étape 0

| Personne | À livrer pour L1 |
| --- | --- |
| Michel | Squelette du service : trois couches, test d'architecture, `CurrentUser` et validation du jeton, format d'erreurs, schéma JPA avec Hibernate Spatial, module dans la CI, santé du service. Interface `AuditRecorder`. Interfaces (b) et (c). |
| Sonia | Conteneur PostGIS dans le compose. Interface (a) avec une première version fournissant des limites codées en dur pour les tests. Note sur le format des requêtes Overpass. |
| Nel | Interface (d) et signatures du moteur. Les cinq trajets de test (D8). Première rédaction de ce fichier. |
| Les trois | Atelier, validation de D1 à D9 et des contrats, fusion de `contrats.md` dans `dev`. |

## 3. Décisions d'organisation

| N° | Sujet | Décision proposée |
| --- | --- | --- |
| D1 | Découpage | Quatre sous-modules : `roadnetwork` (Sonia), `trip` (Michel), `scoring` (Nel) et `shared`. Chaque sous-module suit `domain`, `application`, `infrastructure`. Un sous-module n'utilise un autre que par son interface publique. |
| D2 | Unités | Coordonnées WGS 84 (4326), vitesses en km/h, distances et précisions en mètres, cap de 0 à 360 depuis le nord, dates UTC ISO 8601, identifiants UUID. |
| D3 | Identité | Un seul `CurrentUser` (identifiant et rôle), construit à partir du jeton. Aucun sous-module ne lit le jeton. Le conducteur est un UUID, sans clé étrangère vers un autre service. |
| D4 | Service | `navigation-service`, port interne 8083. Routes `/navigation/**` pour le conducteur et `/admin/navigation/**` pour l'administrateur. Rôles : `CONDUCTEUR` et `ADMINISTRATEUR`. |
| D5 | Base | Base `navigation` dans un conteneur PostGIS séparé, port 5434 en développement. Pas de migrations au départ : schéma généré par JPA (`ddl-auto=update`) avec Hibernate Spatial. Tables préfixées `road_`, `trip_`, `scoring_`. |
| D6 | Erreurs | Problem Details avec un code stable. Codes : `TRIP_NOT_FOUND`, `TRIP_NOT_ACTIVE`, `INVALID_POINT`, `BATCH_TOO_LARGE`, `TRIP_NOT_EVALUABLE`, `SPEED_LIMIT_NOT_FOUND`, `RULES_VERSION_NOT_FOUND`, `ZONE_REFRESH_FAILED`. Un trajet qui n'appartient pas au conducteur répond `TRIP_NOT_FOUND`. |
| D7 | Revues | Sonia relue par Michel, Michel par Nel, Nel par Sonia. Pull request de moins de 400 lignes, une par tâche. Le socle L1 est fusionné dans `dev` avant toute autre branche. |
| D8 | Données de test | Cinq trajets JSON dans `src/test/resources/fixtures` : sans excès, excès bref, excès prolongé, tronçon sans limite, GPS imprécis. Propriétaire : Nel. |
| D9 | Audit local | `AuditRecorder` fourni par Michel : action, type et identifiant de la cible, détails. L'acteur et l'heure viennent de `CurrentUser`. |

## 4. Contrats entre les lots

Chaque contrat est une interface dans le code. Le fournisseur la remplit, l'utilisateur l'appelle.

### (a) Limite de vitesse — Sonia fournit, Nel utilise

Une seule opération, par lot de points (jusqu'à 500 par appel).

| Élément | Contenu |
| --- | --- |
| Entrée | Liste de points : latitude, longitude, cap facultatif |
| Sortie par point | `limitKmh` (peut être vide) ; `source` : `ADMIN`, `OSM`, `DEFAULT` ou `UNKNOWN` ; fiabilité : `HIGH`, `MEDIUM`, `LOW` ou `NONE` ; `segmentId` et type de route (peuvent être vides) |
| Sortie globale | Couverture `COMPLETE` ou `PARTIAL` (`PARTIAL` si une zone n'a pas pu être récupérée) |
| Fiabilité | `ADMIN` = `HIGH` ; OSM avec limite = `MEDIUM` ; `DEFAULT` = `LOW` ; `UNKNOWN` = `NONE` |
| Rattachement | Distance maximale 25 m ; si le cap est fourni, écart maximal 45° (ou 180° ± 45° sur une route à double sens) ; entre plusieurs tronçons, le plus proche qui respecte le cap ; sinon `UNKNOWN` |
| Règle d'or | L'appel ne lève jamais d'erreur à cause d'Overpass : en cas d'échec il renvoie `UNKNOWN` et la couverture `PARTIAL`. Le moteur marque alors l'évaluation incomplète et la reprend plus tard. |

### (b) Lecture des positions — Michel fournit, Nel utilise

| Élément | Contenu |
| --- | --- |
| Entrée | Identifiant du trajet |
| Résumé | `tripId`, `userId`, `startedAt`, `endedAt`, statut |
| Positions | Pages de 1 000, triées par `seq` : `seq`, `recordedAt`, `latitude`, `longitude`, `speedKmh`, `accuracyM`, `headingDeg` facultatif, `extras` |
| Règle | `extras` est un dictionnaire nom → nombre |

### (c) Trajet terminé — Michel émet, Nel reçoit

| Élément | Contenu |
| --- | --- |
| Événement | `TripEnded` : `tripId`, `userId`, `endedAt`. Émis après validation de la transaction qui termine le trajet. |
| Traitement | Reçu de manière asynchrone par le moteur, dans sa propre transaction |
| États | `EN_ATTENTE` → `CALCULE`, ou `INCOMPLET`, ou `ECHEC`, ou `NON_EVALUABLE` |
| Non évaluable | Moins de 20 positions, moins de 2 minutes ou moins de 500 m : `NON_EVALUABLE` avec la raison |
| Reprise | Trois tentatives avec attente croissante pour `ECHEC` et `INCOMPLET`, puis relance manuelle par l'administrateur |
| Unicité | Une évaluation par trajet et par version des règles |
| Abandon | Un trajet sans nouvelle position depuis 30 minutes est terminé automatiquement |

### (d) Critère de conduite — Nel définit, tous peuvent en ajouter

Interface Java : `cm.lightway.navigation.scoring.domain.criterion.DrivingCriterion`.

| Élément | Contenu |
| --- | --- |
| Entrée | Contexte du trajet (`tripId`, début, fin) et positions enrichies : les champs de (b) plus `limitKmh`, `source` et fiabilité de (a) ; paramètres du critère pour la version active |
| Sortie | Code du critère ; sous-score de 0 à 100 ; indicateur `evaluated` (faux si les données sont insuffisantes : le critère est alors ignoré dans la moyenne) ; mesures chiffrées nommées ; liste de faits (`type`, début, fin, position, ampleur, détails) |
| Combinaison | Score global = somme (poids × sous-score) / somme des poids, sur les critères évalués seulement |
| Version des règles | Une version = liste de critères avec, pour chacun : actif, poids, paramètres. Les évaluations enregistrent l'identifiant de la version utilisée. |
| Ajout d'un critère | Un composant qui respecte ce contrat, inscrit dans une nouvelle version. Aucune table, aucun autre critère et aucun écran existant n'est à modifier. |

Signatures du moteur : `cm.lightway.navigation.scoring.application.ScoreEngine`.

- `evaluate(TripEnded)` : traitement asynchrone de la fin de trajet, dans la transaction du moteur.
- `recompute(tripId, rulesVersionId)` : recalcul demandé pour une version de règles.

#### Critère vitesse — version 1

| Paramètre | Valeur initiale | Signification |
| --- | --- | --- |
| `toleranceKmh` | 5 | Écart accepté au-dessus de la limite |
| `minimumDurationSeconds` | 5 | En dessous, ce n'est pas un excès |
| `maximumAccuracyM` | 30 | Une position moins précise est ignorée |
| `minimumSpeedKmh` | 5 | En dessous, le véhicule est à l'arrêt |
| `minimumReliability` | `MEDIUM` | Une limite `DEFAULT` ou inconnue n'est pas pénalisée |
| `minimumCoverage` | 0,50 | En dessous, le critère n'est pas évalué |

Formule : `100 × (1 − (0,6 × p1 + 0,4 × p2))`, avec `p1` = durée des excès retenus / durée évaluée et `p2` = min(1 ; dépassement maximal / 30 km/h). Résultat borné entre 0 et 100.

Mesures enregistrées : nombre d'excès, `p1`, dépassement maximal, couverture.

### (e) Journal d'audit — Michel fournit, Sonia et Nel utilisent

Une opération : enregistrer (action, type de cible, identifiant de cible, détails). Actions : `SPEED_LIMIT_SET`, `SPEED_LIMIT_DISABLED`, `SPEED_LIMITS_IMPORTED`, `DEFAULT_LIMIT_CHANGED`, `ZONE_REFRESH_FORCED`, `OVERPASS_URL_CHANGED`, `RULES_VERSION_CREATED`, `RULES_VERSION_ACTIVATED`, `RECOMPUTE_REQUESTED`. Une entrée n'est jamais modifiée.

## 5. Interface avec l'application

À valider avec l'équipe front.

| Usage | REST | GraphQL | Règles |
| --- | --- | --- | --- |
| Démarrer un trajet | `POST /navigation/trips` | `startTrip` | Renvoie `tripId` ; état `EN_COURS` |
| Envoyer des positions | `POST /navigation/trips/{id}/points` | `sendTripPoints` | 200 positions au maximum ; chaque position porte `seq` ; réponse : acceptées et doublons ignorés |
| Terminer, annuler | `POST …/end` et `…/cancel` | `endTrip`, `cancelTrip` | Un trajet annulé n'est jamais évalué |
| Historique, détail | `GET /navigation/trips` et `/{id}` | `myTrips`, `myTrip` | Pagination ; le détail contient l'évaluation et les faits |
| Limite à une position | `GET /navigation/speed-limits` | `speedLimitAt` | Position et cap |
| Rechercher un lieu | `GET /navigation/places?q=…` | `searchPlaces` | Texte d'au moins 3 caractères ; 10 résultats au plus |
| Destinations | `POST`, `GET`, `DELETE /navigation/destinations` | `saveDestination`, `myDestinations`, `deleteDestination` | Propres au conducteur connecté |
| Limites le long d'un tracé | `POST /navigation/speed-limits/along` | `speedLimitsAlong` | Jusqu'à 500 points |

Validation d'une position : latitude entre −90 et 90, longitude entre −180 et 180, vitesse entre 0 et 300 km/h, précision positive, date ni dans le futur (au-delà d'une minute) ni avant le début du trajet (moins une minute). Un `seq` déjà reçu est ignoré et compté comme doublon. Une position invalide est refusée avec `INVALID_POINT`.

## 6. Conservation et paramètres

| Sujet | Proposition | Qui tranche |
| --- | --- | --- |
| Conservation des positions | 30 jours, réglable | Équipe |
| Conservation des résultats | 24 mois | Équipe, puis validation juridique |
| Trace du trajet | Calculée à la fin, simplifiée à 5 m près | Michel |
| Serveur Overpass | Serveur public au départ, adresse configurable | Sonia |
| Validité du cache | 30 jours par zone | Sonia |

## 7. Trajets de test D8

Fichiers dans `services/navigation-service/src/test/resources/fixtures` :

| Fichier | Cas | Résultat attendu pour le critère vitesse |
| --- | --- | --- |
| `trip-no-speeding.json` | Vitesses sous la limite | Critère évalué, aucun fait `SPEEDING`, sous-score 100 |
| `trip-brief-speeding.json` | Excès de 3 secondes | Critère évalué, aucun fait retenu (durée minimale 5 s) |
| `trip-prolonged-speeding.json` | Excès de 15 secondes | Critère évalué, un fait `SPEEDING` |
| `trip-segment-without-limit.json` | Tronçon sans limite fiable | Aucune pénalité ; critère non évalué si la couverture fiable est sous 50 % |
| `trip-imprecise-gps.json` | Précision supérieure à 30 m | Points ignorés ; critère non évalué si la couverture restante est insuffisante |

Chaque trajet contient au moins 20 positions, dure plus de 2 minutes et dépasse 500 m, pour rester évaluable hors cas de couverture insuffisante.
