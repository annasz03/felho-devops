# Megfigyelhetőség

A Spring Boot Actuator teszi elérhetővé az állapot- és Prometheus-metrikákat. A Prometheus 15 másodpercenként gyűjti a backend metrikáit. A Grafana Prometheus-adatforrással és előre beállított ServiceOps-dashboarddal indul. A naplók JSON-formátumúak; időbélyeget, súlyosságot, naplózót, üzenetet és ellenőrzött vagy generált `correlationId`-t tartalmaznak. A filter az azonosítót az `X-Correlation-ID` fejlécben is visszaadja.

A Micrometer automatikusan rögzíti a HTTP-kérések számát, státuszát és késleltetését. A szolgáltatás-gauge-ok az aktív, egészséges, romlott állapotú és kiesett szolgáltatások számát mutatják. Emellett elérhetők a heartbeat-feldolgozás és a válaszidő időzítői, az állapotellenőrzés időtartama, az aktív incidensek száma és a webhook-kézbesítési hibák.

## SLI/SLO-mutatók és célértékek

- API rendelkezésre állása: `1 - (5xx válaszok / összes HTTP-válasz)` az 5 perces Prometheus-ráta alapján; célérték: 99,5%.
- API-késleltetés: a HTTP-késleltetési hisztogramból számolt p95 kérésidő; célérték: 500 ms alatt.
- Incidensészlelés: a hiányzó heartbeat észlelése legfeljebb két beállított megfigyelési időközön belül.

A Prometheus-riasztási szabályok az API rendelkezésre állását, a p95-késleltetést és bármely szolgáltatás kiesését figyelik. A Prometheus kiértékeli és megjeleníti a szabályok állapotát; az Alertmanager csoportosítja a riasztásokat, és a helyi SMTP-fogadónak továbbítja őket. Az értékek tényleges Prometheus-idősorokból származnak, nem előre beültetett alkalmazás-számlálókból. Új vagy helyi telepítésnél forgalomra és elegendő scrape-időre van szükség, mielőtt a ráták statisztikailag értelmezhetők; előzetes alapértékeket nem feltételezünk.

## Mért helyi SLI/SLO és riasztási útvonal

2026-12-12-én a helyi Compose-környezet Prometheus-adatain, egy gördülő 5 perces ablakban:

- az alkalmazás scrape-target `up` értéke `1` volt;
- a Prometheus a HTTP-kérésszámláló növekményét körülbelül `50,48` kérésre becsülte, az 5xx válaszok növekménye `0` volt, így az API rendelkezésre állási SLI `100%` volt a `99,5%` célhoz képest;
- a p95 késleltetés `0,08053 s` (kb. `80,5 ms`) volt, az `500 ms` cél alatt.

Ez egy rövid, helyi mérési ablak, nem hosszú távú SLO-garancia. A Prometheus `increase()` extrapolálhat, ezért a kérésnövekmény nem egész számként jelenhet meg. A dashboard és a riasztási szabály az 5xx-idősor hiányát nullának kezeli; kérések hiányában az SLI nem tekintendő mérhetőnek.

A hiányzó heartbeat észlelését külön helyi próbával mértük. `MONITOR_EVALUATION_INTERVAL_MS=5000` mellett egy `monitoringIntervalMs=1000`, `failureThreshold=1` beállítású tesztszolgáltatásnál az incidens `2,07 s` alatt nyílt meg, a két ütemezőciklusnak megfelelő `10 s` határ alatt. Ezután érvényes `UP` heartbeatet küldtünk, majd töröltük a tesztszolgáltatást.

A riasztások útvonala: Prometheus → Alertmanager (`v0.35.1`) → helyi SMTP → Mailpit (`v1.35.0`). 2026-12-12-én a `ServiceOpsServiceDown` riasztás `firing` állapotba került, és az e-mail megjelent a Mailpit postaládájában (`[FIRING:1] ServiceOpsServiceDown ...`). A helyi inbox a `http://localhost:8025` címen érhető el. Ez csak helyi demonstráció; a Mailpit loopbackre van kötve, az SMTP TLS nélkül működik a Compose-hálózaton. Éles környezetben hitelesített, TLS-t használó SMTP-fogadót és titokkezelőt kell konfigurálni.

Új helyi környezetben a `docker compose up --build --wait` elindítja a Prometheust, Alertmanagert és Mailpitet is. Riasztás teszteléséhez hozz létre a felületen egy rövid megfigyelési intervallumú szolgáltatást, ne küldj neki heartbeatet, majd ellenőrizd a Prometheus `Alerts` oldalát és a Mailpit postaládáját. A helyreállítás ellenőrzéséhez küldj `UP` heartbeatet; a konfiguráció megoldott állapotú értesítést is küld.

## Élő Grafana-ellenőrzés

2026-12-12-én a helyi Grafana ServiceOps-dashboardja tényleges metrikaadatokat jelenített meg. A fenti Prometheus-lekérdezésekkel számszerű SLI/SLO-mintát is rögzítettünk; ez a rövid mérési ablak nem bizonyít hosszú távú célérték-teljesülést. Külön képernyőkép nem került megőrzésre.

## Élő Kind-ellenőrzés

2026-12-12-én a helyi Kind-klaszter metrics-server szolgáltatása CPU-metrikát adott a backend HPA-nak (`5%/70%` célérték), a Prometheus target és a Grafana health végpont ellenőrzése mellett. Ugyanezen a napon egy frissen létrehozott Kind `v1.37.0` klaszteren lefuttattuk a `scripts/setup-kind-metrics-server.ps1` szkriptet: telepítette a rögzített metrics-server `v0.9.1` kiadást, beállította a helyi TLS-kerülőutat, és a `kubectl top nodes` CPU- és memóriaadatokat adott vissza. A próbához létrehozott klasztert a teszt után töröltük; a szkript meglévő `serviceops-lab` klaszteren történő ismételt futtatása is sikeres volt. A Kind kubelet-tanúsítványának hiányzó IP SAN-ja miatt a helyi laborban szükség van a `--kubelet-insecure-tls` argumentumra. Ez csak izolált fejlesztői laborban elfogadható; éles környezetben megfelelő kubelet-tanúsítványt kell beállítani, és tilos ezt a kerülőutat használni.
