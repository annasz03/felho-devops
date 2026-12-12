# Architekturális döntések

## ADR-001: Spring Boot
- Döntés: Java 21 és Spring Boot 4.0.10.
- Indoklás: érett ökoszisztéma moduláris monolithoz, JPA-hoz, biztonsághoz, ütemezéshez és Actuator-támogatáshoz.
- Alternatívák: Micronaut és Quarkus; a kisebb ismertség és az ökoszisztéma többletterhe miatt nem ezeket választottam.

## ADR-002: Angular
- Döntés: Angular 22, önálló komponensekkel és funkcionális interceptorokkal.
- Indoklás: fejlett útvonalkezelés, űrlapok és nagyobb alkalmazásokhoz használható TypeScript-támogatás.
- Kompromisszum: a build-eszköztár nagyobb, mint a React esetében.

## ADR-003: PostgreSQL
- Döntés: PostgreSQL és Flyway.
- Indoklás: tartós relációs tranzakciók és adatbázis-migrációk.
- Alternatíva: H2, kizárólag teszteléshez.

## ADR-004: Docker Compose
- Döntés: Compose a helyi környezet reprodukálhatóságához.
- Indoklás: az adatbázis, az alkalmazás és a megfigyelhetőségi szolgáltatások egyetlen paranccsal indíthatók.

## ADR-005: Kubernetes and Kustomize
- Döntés: deklaratív Kustomize-overlayek.
- Indoklás: környezetek elkülönítése felhőszolgáltatótól való függés nélkül.

## ADR-006: GitOps
- Döntés: Argo CD az éles kívánt állapot egyeztetéséhez.
- Korlátozás: ez a repository nem hoz létre klasztert, és nem üzemelteti folyamatosan.

## ADR-007: Prometheus and Grafana
- Döntés: Micrometer-metrikák, Prometheus-adatgyűjtés és Grafana-dashboardok.
- Indoklás: helyben futtatható, gyártófüggetlen megfigyelhetőség.

## ADR-008: Az ütemezett állapotellenőrzések sorosítása
- Döntés: az állapotellenőrzés idejére tranzakción belül zároljuk a megfigyelt szolgáltatás adatsorát.
- Indoklás: a Kubernetes több backend-replikát futtathat; az adatbázis-adatsor zárolása megakadályozza, hogy egymással versengő ütemezők ugyanahhoz a szolgáltatáshoz több aktív incidenst nyissanak.
- Kompromisszum: az ellenőrzések várhatnak egymásra, és a heartbeat-kérések rövid ideig várakozhatnak az adott szolgáltatás adatsorára. A jelenlegi terhelés és az ellenőrzések rövidsége mellett ez az egyszerű koordináció megfelelő.

## ADR-009: Helyi Kind Ingress
- Döntés: az opcionális helyi Ingress-ellenőrzéshez verziórögzített Traefik Helm-kiadást használunk, külön az alkalmazás Argo CD-alkalmazásától.
- Indoklás: az alkalmazás Kustomize-manifestje `nginx` IngressClass-nevet használ; a helyi Traefik ehhez az osztályhoz rendelhető, így nem szükséges elavult ingress-nginx controllert telepíteni.
- Korlátozás: a development értékfájl csak Kind port-forwardos próbához való, és `127.0.0.1` címet hirdet. Nem éles konfiguráció, és a Helm-kiadást külön kell telepíteni.
