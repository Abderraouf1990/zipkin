# zipkin (démo Spring Boot)

Ce dépôt contient une application Spring Boot de démonstration appelée `zipkin`. Le focus du README est technique : build, configuration, observabilité et dépannage. Le métier (gestion des monnaies) est volontairement simple.

---

## Sommaire

- Aperçu
- Prérequis
- Build & run
- Configuration technique détaillée
  - Build / Java / dépendances
  - Fichiers de configuration importants
  - Logging (Logback + Loki)
  - Observabilité (Prometheus, Grafana, Zipkin)
  - Base de données (H2)
- Endpoints principaux
- Déploiement local (Prometheus / Grafana / Loki)
- Vérifications & commandes utiles
- Troubleshooting (erreurs données : DynamicClassLoadingException / NoClassDefFoundError)
- Ressources / pistes d'amélioration

---

## Aperçu

Application Spring Boot minimale exposant quelques endpoints REST pour manipuler des "currencies" et démontrant l'intégration d'observabilité : Micrometer (Prometheus), tracing Zipkin/Brave, et une configuration Logback avec un appender Loki.

La configuration et les scripts Docker Compose pour Prometheus/Grafana/Loki se trouvent dans le projet.

---

## Prérequis

- Java (version utilisée dans le projet : spécifiée dans `pom.xml` : `java.version=25`).
- Maven 3.x
- Docker & Docker Compose (pour lancer Prometheus/Grafana/Loki localement)
- PowerShell (ou équivalent) si vous êtes sur Windows — les commandes de cette README sont indiquées pour PowerShell.

---

## Build & run

1) Vérifier Maven / Java :

```powershell
mvn -v
java -version
```

2) Construire le jar :

```powershell
mvn clean package -DskipTests
```

3) Lancer l'application :

```powershell
java -jar target\zipkin-0.0.1-SNAPSHOT.jar
```

L'application démarre sur le port configuré (voir `application.properties`, par défaut `server.port=8085`).

Pour lancer les tests :

```powershell
mvn test
```

---

## Configuration technique détaillée

### Build / Java / Spring Boot / dépendances

- Build : Maven (fichiers `pom.xml`).
- Java : version définie dans `pom.xml` = 25.
- Spring Boot parent : `spring-boot-starter-parent` version `4.0.0`.

Dépendances notables (voir `pom.xml`) :
- spring-boot-starter-web
- spring-boot-starter-data-jpa, H2 (base en mémoire)
- micrometer-core + micrometer-registry-prometheus (metrics)
- micrometer tracing / zipkin / brave (tracing)
- com.github.loki4j:loki-logback-appender:1.6.0 (appender Logback -> Loki)
- lombok (annotation processor)

Remarque : certaines classes utilisées dans `logback-spring.xml` (ex. `net.logstash.logback.encoder.LogstashEncoder`) n'ont pas d'entrée explicite dans `pom.xml` dans ce dépôt; tant que ces appenders sont définis mais non utilisés, l'absence n'affecte pas le démarrage, mais si vous activez l'appender JSON il faudra ajouter la dépendance `net.logstash.logback:logstash-logback-encoder`.

### Fichiers de configuration importants

- `pom.xml` : dépendances & configuration build.
- `src/main/resources/application.properties` : propriétés Spring Boot principales :
  - `spring.application.name=zipkin`
  - `server.port=8085`
  - Tracing Zipkin configuré vers `http://host.docker.internal:9411/api/v2/spans`
  - Actuator exposé : `/actuator/prometheus`, `/actuator/health`, `/actuator/info` (base path `/actuator`)
  - Datasource : H2 en mémoire (`jdbc:h2:mem:dcbapp`), console H2 activée
  - `logging.config=classpath:logback-spring.xml` (fichier de config Logback)

- `src/main/resources/logback-spring.xml` : configuration Logback. Points clés :
  - Console appender (`CONSOLE`) et RollingFile appender (`FILE`) pour logs locaux.
  - Appender `LOKI` utilisant `com.github.loki4j.logback.Loki4jAppender` pointant par défaut vers `http://host.docker.internal:3100/loki/api/v1/push`.
  - Un appender JSON nommé `JSON` (utilisant `net.logstash.logback.encoder.LogstashEncoder`) est présent mais non référencé par défaut.
  - Le `root` logger référence `CONSOLE`, `FILE` et `LOKI` (donc Loki est activé par défaut dans cette config).

### Logging & Loki

- Le projet est configuré pour envoyer des logs à Loki via `LOKI` appender (URL `host.docker.internal:3100`).
- Dépendance dans `pom.xml` : `com.github.loki4j:loki-logback-appender:1.6.0`.
- Problème fréquent rencontré (voir section Troubleshooting) : incompatibilité entre la version de l'appender Loki / logback gérée par Spring Boot et la version de `logback-core` présente sur le classpath, provoquant `DynamicClassLoadingException` / `NoClassDefFoundError` au démarrage. Si Loki n'est pas nécessaire, il est plus sûr de commenter l'appender ou retirer `appender-ref` du `root` pour éviter l'échec au démarrage.

### Observabilité

- Tracing : Zipkin/Brave via `spring-boot-starter-zipkin` et Micrometer tracing. `management.tracing.zipkin.endpoint` pointe vers `http://host.docker.internal:9411/api/v2/spans`.
- Metrics : Micrometer + registry Prometheus. L'endpoint Prometheus est exposé par Actuator : `/actuator/prometheus`.
- Prometheus config : `prometheus/prometheus.yml` scrappe `host.docker.internal:8085` (application) et expose Prometheus UI sur `9090`.
- Grafana : template de dashboard dans `grafana/monitoring-template.json`.

### Base de données

- H2 en mémoire. Propriétés définies dans `application.properties`.
- Scripts SQL présents : `src/main/resources/schema.sql` et `data.sql` (chargés à la construction/initialisation selon `spring.jpa.hibernate.ddl-auto` — ici `none`, vérifier le comportement attendu pour vos tests).

---

## Endpoints principaux

- API Currency:
  - POST /api/v1/currency  -> crée une monnaie (JSON body: `CurrencyDto`)
  - PUT  /api/v1/currency  -> met à jour une monnaie
  - GET  /api/v1/currency  -> liste toutes les monnaies
  - GET  /api/v1/currency/{code} -> récupère par code

- Actuator:
  - GET /actuator/prometheus
  - GET /actuator/health
  - GET /actuator/info

- H2 console (si nécessaire) : activée (port appli), URL par défaut `/h2-console` (vérifier mapping exact si requis).

---

## Déploiement local (Prometheus / Grafana / Loki)

Le dossier `prometheus/` contient un `docker-compose.yaml` qui démarre Prometheus, Grafana, Loki et Promtail.

1) Lancer la stack (depuis le répertoire racine du projet) :

```powershell
docker-compose -f prometheus/docker-compose.yaml up -d
```

2) Accéder aux services :
- Prometheus UI: http://localhost:9090
- Grafana: http://localhost:3000
- Loki API: http://localhost:3100

3) Le `prometheus.yml` fourni scrappe l'application (target: `host.docker.internal:8085`). Sur Windows Docker Desktop, `host.docker.internal` permet aux containers d'atteindre l'hôte.

Remarque : si vous n'utilisez pas Docker Desktop ou `host.docker.internal` n'est pas disponible, adaptez les cibles/URL en conséquence.

---

## Vérifications & commandes utiles

- Build et package : `mvn clean package -DskipTests`
- Lancer : `java -jar target\zipkin-0.0.1-SNAPSHOT.jar`
- Tester endpoints (exemple PowerShell + curl) :

```powershell
curl -s -X GET http://localhost:8085/api/v1/currency | jq
```

- Vérifier Actuator Prometheus :

```powershell
curl http://localhost:8085/actuator/prometheus | Select-String "http_server_requests"
```
