# ServiceOps

A ServiceOps egy egyéni fejlesztő által is karbantartható szolgáltatásfigyelő és incidenskezelő rendszer. A felhasználókat, szolgáltatásokat, heartbeateket és incidenseket PostgreSQL-ben tárolja; a backend figyeli az elmaradó heartbeateket; az eredményeket Angular-irányítópulton és Prometheus-metrikákon keresztül teszi elérhetővé.

A projekt egy egyéni egyetemi beadandóhoz készült. Mikroszolgáltatások helyett moduláris monolit architektúrát használ, hogy a megfigyelés, a biztonság, az adattárolás, a kiadás és a helyreállítás folyamata fejlesztői gépen is reprodukálható maradjon.

## Funkciók

- BCrypt-alapú jelszótárolás, aláírt JWT-vel történő bejelentkezés, védett API-k, tulajdonoshoz kötött szolgáltatások és incidensek, valamint szolgáltatásonkénti heartbeat-kulcsok.
- Heartbeat-adatok tartós tárolása, ütemezett állapotellenőrzés, ismétlődő incidensek megelőzése és helyreálláskor az incidensek lezárása.
- Incidensek nyugtázása, megjegyzések és aszinkron webhookértesítések korlátozott kérési időtúllépéssel és újrapróbálkozással.
- Angular-felület regisztrációhoz, bejelentkezéshez, irányítópulthoz, szolgáltatásfelvételhez, incidenskezeléshez és beállításokhoz.
- PostgreSQL/Flyway, Docker Compose, Prometheus/Grafana, GitHub Actions, Kustomize-overlayek és Argo CD-konfiguráció.

## Helyi indítás

Előfeltételek: Docker Desktop vagy Docker Engine Compose-támogatással, Windows PowerShell, valamint (a helyi tesztekhez) Java 21/Maven, Node 24/npm és Chromium.

```powershell
Copy-Item .env.example .env
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\init-local-env.ps1
docker compose up --build --wait
```

A hitelesítőadatokat előkészítő szkript véletlenszerű, csak helyi használatra szánt értékekkel tölti ki a hiányzó vagy példaértékű beállításokat a `.env` fájlban. Újrafuttatáskor megtartja a már beállított értékeket. A Git figyelmen kívül hagyja a `.env` fájlt. Ezeket az értékeket ne használd helyi fejlesztői környezeten kívül. Egyedi UI-host esetén a `CORS_ALLOWED_ORIGINS` változóban add meg a megbízható böngésző-origin-ek vesszővel elválasztott listáját.

| Összetevő | Cím |
|---|---|
| Angular-felület | http://localhost:4200 |
| Backend API | http://localhost:8080/api/v1 |
| Actuator állapotellenőrzés | http://localhost:8080/actuator/health |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (felhasználónév: `admin`; a jelszó a `.env` fájlban található) |

A Docker Compose csak a helyi gép loopback interfészén teszi elérhetővé a szolgáltatásokat. Regisztrálj a felületen, majd hozz létre egy figyelt szolgáltatást. Mentsd el a létrehozáskor egyszer megjelenített API-kulcsot, állítsd be a `SERVICE_ID` és `SERVICE_API_KEY` környezeti változókat, majd küldj heartbeatet:

```powershell
$serviceId = $env:SERVICE_ID
$headers = @{ "X-Service-API-Key" = $env:SERVICE_API_KEY }
$body = @{ status = "UP"; responseTimeMs = 35 } | ConvertTo-Json
Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/v1/heartbeats/$serviceId" `
  -Headers $headers `
  -ContentType "application/json" `
  -Body $body
```

Leállításhoz használd a `docker compose down` parancsot; ez megőrzi a PostgreSQL névvel ellátott kötetét. A `docker compose down -v` törli a helyi adatbázis-adatokat.

## Tesztek és ellenőrzések

```powershell
cd backend
mvn verify

cd ..\frontend
npm ci
npm test
npm run build

cd ..\e2e
npm ci
npx playwright install chromium
npm test
```

A Playwright E2E-konfiguráció CI-n kívül rövidített állapotellenőrzési időközzel indítja el a Compose-környezetet. A három folyamat a fiók- és szolgáltatásregisztrációt, a hibás és érvényes heartbeat-kulcs kezelését, valamint az elmaradó heartbeat után keletkező incidens helyreállítását ellenőrzi.

## Kubernetes és GitOps

Telepítsd helyben egy előre létrehozott Kind-klaszterre:

```powershell
Copy-Item .env.example .env
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\init-local-env.ps1
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\deploy-kind.ps1
kubectl port-forward service/frontend 4200:80 -n serviceops-development
```

A szkript felépíti és betölti a helyi konténerképeket, a `.env` fájlból Kubernetes Secretet hoz létre a névtérben, alkalmazza a development Kustomize-overlayt, majd megvárja mindkét telepítés sikeres indulását. A staging és production overlayek külön névteret és ingress-hostot használnak (`serviceops-staging.local`, `serviceops.local`); development esetén a dokumentált localhost port-forward és a `serviceops-development.local` használható. Promóció előtt állítsd a képcímkéket egy megváltoztathatatlan commit SHA-ra. Visszaállításhoz használd a `kubectl rollout undo deployment/backend -n serviceops-production` parancsot, majd ugyanígy a frontend deploymentre.

A `gitops/argocd/` könyvtár Argo CD-alkalmazásai a development és production overlayeket követik; ehhez telepített, a repositoryhoz hozzáférő Argo CD szükséges. A CI `main` ágra történő push esetén SHA-címkézett képeket publikál, és frissíti a development kívánt állapotát Gitben; ezt a development alkalmazás automatikusan egyezteti a klaszter állapotával. A staging/production promócióhoz felülvizsgált Git-módosítás szükséges, megváltoztathatatlan SHA-címkével. A távoli workflow-futás eredménye és a klaszterszinkron nincs ebből a helyi környezetből igazolva.

Az alkalmazás szinkronizálása előtt biztonságos, külső módon — például titokkezelővel — hozd létre a cél-névtérben a `serviceops-secrets` Secretet. A Kind-segédszkript development esetén ezt elvégzi. Az Argo CD-alkalmazások regisztrálásához futtasd:

```powershell
kubectl apply -f .\gitops\argocd\serviceops-development.yaml
kubectl apply -f .\gitops\argocd\serviceops.yaml
```

## Mentés és visszaállítás

Futó Compose-adatbázis mellett:

```powershell
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\backup-db.ps1
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\restore-db.ps1 -File .\backups\serviceops-YYYYMMDD-HHMMSS.dump
powershell.exe -ExecutionPolicy Bypass -NoProfile -File .\scripts\test-recovery.ps1
```

A mentés PostgreSQL egyedi, binárisbiztos formátumát használja; az alapértelmezett helyi megőrzési idő 14 nap. A `test-recovery.ps1` egyedi nevű, elkülönített Compose-projektet és kötetet hoz létre, elindítja a backendet a séma inicializálásához, majd beszúr egy jelölőrekordot, mentést készít, törli a rekordot, visszaállítja a mentést, ellenőrzi a rekordot, végül csak az ideiglenes környezetet távolítja el. A szokásos Compose-adatbázist nem módosítja. Az eredményeket és korlátozásokat a [helyreállítási dokumentáció](docs/disaster-recovery.md) ismerteti.

## Architektúra és bizonyítékok

- Architektúra és döntések: [docs/architecture.md](docs/architecture.md), [docs/architecture-decisions.md](docs/architecture-decisions.md)
- Biztonság és megfigyelhetőség: [docs/security.md](docs/security.md), [docs/observability.md](docs/observability.md)
- CI/CD és helyreállítás: [docs/ci-cd.md](docs/ci-cd.md), [docs/disaster-recovery.md](docs/disaster-recovery.md)
- Felhasználói folyamatok és AI-használat: [docs/user-journeys.md](docs/user-journeys.md), [docs/ai-usage.md](docs/ai-usage.md)
- Követelményenkénti bizonyítékok: [docs/grading-matrix.md](docs/grading-matrix.md)

Az értékelési mátrix különválasztja a megvalósított képességeket a ténylegesen lefuttatott ellenőrzésektől. A helyi manifest-renderelés vagy Docker-build önmagában nem bizonyítja, hogy a távoli GitHub Actions workflow vagy az Argo CD-szinkron is lefutott.

## Hibaelhárítás

- Ha a Compose hiányzó hitelesítőadatokra panaszkodik, másold át a `.env.example` fájlt `.env` néven, majd futtasd a `scripts/init-local-env.ps1` szkriptet.
- Ha egy port foglalt, módosítsd a hozzá tartozó értéket a `.env` fájlban.
- Ha a backend nem válik egészségessé, nézd meg a `docker compose logs backend postgres` kimenetét.
- A konténerek kézi törlése nélkül indítsd újra a környezetet a `docker compose down` paranccsal; a `-v` kapcsolót csak akkor használd, ha törölni akarod a helyi adatokat.
