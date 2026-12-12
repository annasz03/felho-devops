# Architektúra

A ServiceOps moduláris monolit. A Spring Boot kezeli a hitelesítést, a szolgáltatások megfigyelését, az incidensek életciklusát, a tartós adattárolást és az integrációkat. Az üzemeltetői felületet az Angular biztosítja. Az elsődleges adattár a PostgreSQL.

```mermaid
flowchart LR
  Browser -->|HTTPS| Angular
  Angular -->|REST / JWT| Spring[Spring Boot]
  Heartbeat[Külső alkalmazás] -->|API-kulcs| Spring
  Spring --> PostgreSQL
  Spring -->|async HTTP POST| Webhook
  Spring -->|/actuator/prometheus| Prometheus
  Prometheus --> Grafana
```

## Backend
A backend controllereket, DTO-kat, szolgáltatásokat, repository-kat és JPA-entitásokat használ. Az ütemezett állapotellenőrzés összeveti az utolsó heartbeat időpontját a szolgáltatás ellenőrzési időközével és hibaküszöbével, majd szükség esetén incidenst nyit vagy zár le.

## Hitelesítés
A regisztráció BCrypt segítségével hasheli a jelszavakat. Bejelentkezéskor az alkalmazás aláírt JWT-t ad ki. A Bearer-tokenes kéréseket a `JwtFilter` hitelesíti; a szolgáltatás-heartbeatek külön, BCrypt-tel ellenőrzött API-kulcsot használnak.
A böngészőből engedélyezett origin-ek a `CORS_ALLOWED_ORIGINS` változóban állíthatók be, így ugyanaz az API működik a helyi Compose-proxy és a környezetenkénti Kubernetes ingress-hostok mögött is.

## Incidens-életciklus
Az incidens állapotai: OPEN → ACKNOWLEDGED → RESOLVED. A szolgáltatás helyreállásakor az alkalmazás lezárja az aktív incidenst, és webhookot küld.
