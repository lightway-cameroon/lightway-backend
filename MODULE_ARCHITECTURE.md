# Guide d’architecture des modules — Backend Lightway

Ce guide s’adresse aux agents IA qui créent ou font évoluer des modules dans
les services Java de ce backend. Il définit les responsabilités attendues des
couches et les règles de dépendance à respecter pour tous les services.

## Références

- `services/utilisateurs-service/src/main/java/cm/lightway/utilisateurs/audit`
  est la référence principale pour les responsabilités et l’organisation des
  couches application, domaine et infrastructure.
- `services/navigation-service/src/main/java/cm/lightway/navigation_service/roadnetwork`
  illustre un cas d’usage métier avec son port et son adaptateur.
- `services/navigation-service/src/main/java/cm/lightway/navigation_service/trip`
  illustre la séparation des objets métier et des modèles JPA, avec des
  adaptateurs de persistance.

Ces modules servent de références de conception; les dépendances et le code
propres à un module ne doivent pas être copiés sans vérifier leur pertinence.

## Structure recommandée

Créer chaque module sous le package racine de son service, par exemple
`src/main/java/<package_du_service>/<module>`. Ajouter uniquement les
sous-dossiers utiles au module.

```text
<module>/
  application/
    events/
    usecases/
      commands/
      queries/
  domain/
    entities/
    enums/
    exceptions/
    repositories/
  infrastructure/
    api/
      controllers/
      requests/
      responses/
    configuration/
    persistence/
      entities/
      repositories/
    services/
```

| Couche/dossier | Responsabilité |
| --- | --- |
| `application/usecases/commands` | Orchestrer les opérations qui modifient l’état métier. |
| `application/usecases/queries` | Orchestrer les lectures et recherches. |
| `application/events` | Définir les événements applicatifs ou métier échangés entre composants. |
| `domain/entities` | Porter les règles et l’état métier, sans dépendance technique. |
| `domain/enums`, `domain/exceptions` | Définir les concepts et erreurs du domaine. |
| `domain/repositories` | Déclarer les ports dont l’application a besoin, exprimés en types du domaine. |
| `infrastructure/api` | Adapter les protocoles externes HTTP aux cas d’usage; isoler les DTO d’API. |
| `infrastructure/persistence/entities` | Définir les modèles de stockage et annotations ORM. |
| `infrastructure/persistence/repositories` | Implémenter les ports du domaine et contenir les interfaces propres à l’ORM. |
| `infrastructure/services` | Implémenter les intégrations techniques, listeners, tâches planifiées et adaptateurs d’événements. |
| `infrastructure/configuration` | Assembler les cas d’usage et leurs dépendances. |

## Règles de dépendance

1. Les contrôleurs dépendent des cas d’usage, jamais de Spring Data/JPA.
2. Les cas d’usage dépendent des interfaces du domaine, pas des adaptateurs
   d’infrastructure.
3. Le domaine ne dépend ni de Spring, ni de JPA, ni de HTTP, ni d’une base de
   données.
4. Les interfaces de `domain/repositories` ne prolongent pas
   `JpaRepository`; elles échangent des objets métier et des résultats propres
   au domaine/application.
5. Les adaptateurs d’infrastructure convertissent entre objets métier, DTO
   externes et modèles de stockage.
6. Les modèles JPA restent dans `infrastructure/persistence/entities`; ne pas
   annoter les entités métier avec JPA.
7. La configuration du module assemble explicitement les cas d’usage et les
   ports lorsque l’injection automatique ne suffit pas.
8. Ne créer ni dossiers vides, ni couches abstraites sans besoin démontré.

## Liste de contrôle pour les agents

- [ ] Les nouveaux fichiers sont rangés selon leur responsabilité.
- [ ] Le sens des dépendances respecte les règles ci-dessus.
- [ ] Les contrôleurs ne contiennent pas de logique métier ni d’accès direct à
      la persistance.
- [ ] Les conversions entre domaine et stockage sont dans les adaptateurs.
- [ ] Les tests couvrent les cas d’usage concernés et, si la persistance
      change, la conversion et les requêtes de l’adaptateur.
- [ ] Le module compile et ses tests ciblés passent.
- [ ] Toute dépendance de l’application à un framework (par exemple
      `@Transactional`) est signalée et justifiée; elle ne doit pas être
      présentée comme une indépendance totale du framework.

## Écart connu dans le module Navigation Trip

Les cas d’usage de `trip` dans Navigation utilisent actuellement
`@Transactional`. Le domaine reste sans dépendance Spring/JPA, mais cette
annotation lie la couche application à Spring. Les nouveaux modules doivent
éviter de reproduire cette dépendance lorsqu’une frontière transactionnelle
peut être configurée dans l’infrastructure. Si elle est conservée, la décision
doit être documentée.
