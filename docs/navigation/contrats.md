# Contrats du module Navigation

Rédaction alignée sur l'architecture actuelle de `navigation-service` (`cm.lightway.navigation_service`). Les valeurs chiffrées restent des valeurs initiales.

Les identifiants du code (champs, classes, tables) sont en anglais. La documentation et les messages restent en français. Les énumérations déjà livrées par les lots A et B conservent leurs noms actuels (`DEFAUT`, `INCONNUE`, `MOYENNE`, `PARTIELLE`, `TERMINE`).

## 1. Méthode

- Un atelier de 45 minutes (Sonia, Michel, Nel) valide ou corrige les décisions D1 à D9 et les contrats de la section 4.
- Le résultat est ce fichier, fusionné dans `dev`.
- Après L1, modifier un contrat exige une annonce aux deux autres, une pull request qui ne touche que le contrat, et leur accord.

## 2. Livrables

| Personne | Rôle |
| --- | --- |
| Michel | Squelette, jeton, CI, audit, trajets. Interfaces (b) et (c). |
| Sonia | PostGIS, limites de vitesse. Interface (a). |
| Nel | Interface (d), moteur de score, critère vitesse, trajets de test, ce fichier. |
| Les trois | Atelier, validation de D1 à D9 et des contrats. |

## 3. Décisions d'organisation

| N° | Sujet | Décision |
| --- | --- | --- |
| D1 | Découpage | Quatre sous-modules sous `cm.lightway.navigation_service` : `roadnetwork` (Sonia), `trip` (Michel), `scoring` (Nel) et `shared`. Chaque sous-module suit `domain`, `application`, `infrastructure`. Un sous-module n'utilise un autre que par son interface publique. |
| D2 | Unités | Coordonnées WGS 84 (4326), vitesses en km/h, distances et précisions en mètres, cap de 0 à 360 depuis le nord, dates UTC ISO 8601, identifiants UUID. |
| D3 | Identité | Un seul `CurrentUser` / `AuthenticatedCaller` (identifiant et rôle), construit à partir du jeton. Aucun sous-module ne lit le jeton. Le conducteur est un UUID, sans clé étrangère vers un autre service. |
| D4 | Service | `navigation-service`, port interne 8083. Routes `/navigation/**` pour le conducteur et `/admin/navigation/**` pour l'administrateur. Rôles : `CONDUCTEUR` et `ADMINISTRATEUR`. |
| D5 | Base | Base `navigation` PostGIS. Pas de migrations au départ : schéma généré par JPA (`ddl-auto=update`) avec Hibernate Spatial. Tables préfixées `road_`, `trip_`, `scoring_`. |
| D6 | Erreurs | Problem Details avec un code stable. Codes : `TRIP_NOT_FOUND`, `TRIP_NOT_ACTIVE`, `INVALID_POINT`, `BATCH_TOO_LARGE`, `TRIP_NOT_EVALUABLE`, `SPEED_LIMIT_NOT_FOUND`, `RULES_VERSION_NOT_FOUND`, `ZONE_REFRESH_FAILED`. |
| D7 | Revues | Sonia relue par Michel, Michel par Nel, Nel par Sonia. |
| D8 | Données de test | Cinq trajets JSON dans `src/test/resources/fixtures` : sans excès, excès bref, excès prolongé, tronçon sans limite, GPS imprécis. Propriétaire : Nel. |
| D9 | Audit local | `AuditRecorder` : action, type et identifiant de la cible, détails. L'acteur et l'heure viennent de l'appelant authentifié. |

## 4. Contrats entre les lots

Chaque contrat est une interface dans le code. Le fournisseur la remplit, l'utilisateur l'appelle.

### (a) Limite de vitesse — Sonia fournit, Nel utilise

Interface : `cm.lightway.navigation_service.shared.application.SpeedLimitLookup`.

Une seule opération, par lot de points (jusqu'à 500 par appel).

| Élément | Contenu |
| --- | --- |
| Entrée | Liste de `GeoPoint` : latitude, longitude, cap facultatif |
| Sortie par point | `limitKmh` (peut être vide) ; `source` : `ADMIN`, `OSM`, `DEFAUT` ou `INCONNUE` ; fiabilité : `ELEVEE`, `MOYENNE`, `FAIBLE` ou `AUCUNE` ; `segmentId` et type de route (peuvent être vides) |
| Sortie globale | Couverture `COMPLETE` ou `PARTIELLE` |
| Fiabilité | `ADMIN` = `ELEVEE` ; OSM avec limite = `MOYENNE` ; `DEFAUT` = `FAIBLE` ; `INCONNUE` = `AUCUNE` |
| Règle d'or | L'appel ne lève jamais d'erreur à cause d'Overpass : en cas d'échec il renvoie `INCONNUE` et la couverture `PARTIELLE`. Le moteur marque alors l'évaluation incomplète. |

### (b) Lecture des positions — Michel fournit, Nel utilise

Interface publique : `cm.lightway.navigation_service.shared.application.TripPositionsLookup`.

| Élément | Contenu |
| --- | --- |
| Entrée | Identifiant du trajet |
| Résumé | `tripId`, `userId`, `startedAt`, `endedAt`, statut |
| Positions | Triées par `seq` : `seq`, `recordedAt`, `latitude`, `longitude`, `speedKmh`, `accuracyM`, `headingDeg` facultatif, `extras` |
| Règle | `extras` est un dictionnaire nom → nombre |

### (c) Trajet terminé — Michel émet, Nel reçoit

| Élément | Contenu |
| --- | --- |
| Événement | `TripEnded` : `tripId`, `userId`, `endedAt`. Émis après validation de la transaction qui termine le trajet. |
| Traitement | Reçu de manière asynchrone par le moteur, dans sa propre transaction |
| États | `EN_ATTENTE` → `CALCULE`, ou `INCOMPLET`, ou `ECHEC`, ou `NON_EVALUABLE` |
| Non évaluable | Moins de 20 positions, moins de 2 minutes ou moins de 500 m : `NON_EVALUABLE` avec la raison |
| Reprise | Trois tentatives pour `ECHEC` et `INCOMPLET` |
| Unicité | Une évaluation par trajet et par version des règles |
| Annulation | Un trajet annulé n'est jamais évalué |

### (d) Critère de conduite — Nel définit, tous peuvent en ajouter

Interface Java : `cm.lightway.navigation_service.scoring.domain.criterion.DrivingCriterion`.

| Élément | Contenu |
| --- | --- |
| Entrée | Contexte du trajet (`tripId`, début, fin) et positions enrichies : les champs de (b) plus `limitKmh`, `source` et fiabilité de (a) ; paramètres du critère pour la version active |
| Sortie | Code du critère ; sous-score de 0 à 100 ; indicateur `evaluated` (faux si les données sont insuffisantes : le critère est alors ignoré dans la moyenne) ; mesures chiffrées nommées ; liste de faits (`type`, début, fin, position, ampleur, détails) |
| Combinaison | Score global = somme (poids × sous-score) / somme des poids, sur les critères évalués seulement |
| Version des règles | Une version = liste de critères avec, pour chacun : actif, poids, paramètres. Les évaluations enregistrent l'identifiant de la version utilisée. |
| Ajout d'un critère | Un composant qui respecte ce contrat, inscrit dans une nouvelle version. |

Signatures du moteur : `cm.lightway.navigation_service.scoring.application.ScoreEngine`.

- `evaluate(tripId)` : traitement de la fin de trajet, dans la transaction du moteur.
- `recompute(tripId, rulesVersionId)` : recalcul demandé pour une version de règles.

#### Critère vitesse — version 1

| Paramètre | Valeur initiale | Signification |
| --- | --- | --- |
| `toleranceKmh` | 5 | Écart accepté au-dessus de la limite |
| `minimumDurationSeconds` | 5 | En dessous, ce n'est pas un excès |
| `maximumAccuracyM` | 30 | Une position moins précise est ignorée |
| `minimumSpeedKmh` | 5 | En dessous, le véhicule est à l'arrêt |
| `minimumReliability` | `MOYENNE` | Une limite `FAIBLE` ou `AUCUNE` n'est pas pénalisée |
| `minimumCoverage` | 0,50 | En dessous, le critère n'est pas évalué |

Formule : `100 × (1 − (0,6 × p1 + 0,4 × p2))`, avec `p1` = durée des excès retenus / durée évaluée et `p2` = min(1 ; dépassement maximal / 30 km/h). Résultat borné entre 0 et 100.

Mesures enregistrées : nombre d'excès, `p1`, dépassement maximal, couverture.

### (e) Journal d'audit — Michel fournit, Sonia et Nel utilisent

Une opération : enregistrer (action, type de cible, identifiant de cible, détails). Une entrée n'est jamais modifiée.

Actions utilisées par le scoring : `RULES_VERSION_CREATED`, `RULES_VERSION_ACTIVATED`, `RECOMPUTE_REQUESTED`.

Administration des versions (C-5) : `POST/GET /admin/navigation/rules-versions`, `POST …/{id}/activate`, `POST …/{id}/recompute`, suivi via `GET /admin/navigation/recompute-jobs/{id}`.

## 5. Trajets de test D8

Fichiers dans `services/navigation-service/src/test/resources/fixtures` :

| Fichier | Cas | Résultat attendu pour le critère vitesse |
| --- | --- | --- |
| `trip-no-speeding.json` | Vitesses sous la limite | Critère évalué, aucun fait `SPEEDING`, sous-score 100 |
| `trip-brief-speeding.json` | Excès de 3 secondes | Critère évalué, aucun fait retenu (durée minimale 5 s) |
| `trip-prolonged-speeding.json` | Excès de 15 secondes | Critère évalué, un fait `SPEEDING` |
| `trip-segment-without-limit.json` | Tronçon sans limite fiable | Aucune pénalité ; critère non évalué si la couverture fiable est sous 50 % |
| `trip-imprecise-gps.json` | Précision supérieure à 30 m | Points ignorés ; critère non évalué si la couverture restante est insuffisante |

Chaque trajet contient au moins 20 positions, dure plus de 2 minutes et dépasse 500 m, pour rester évaluable hors cas de couverture insuffisante.
