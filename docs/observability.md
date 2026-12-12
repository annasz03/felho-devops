# Megfigyelhetőség

A Spring Boot Actuator teszi elérhetővé az állapot- és Prometheus-metrikákat. A Prometheus 15 másodpercenként gyűjti a backend metrikáit. A Grafana Prometheus-adatforrással és előre beállított ServiceOps-dashboarddal indul. A naplók JSON-formátumúak; időbélyeget, súlyosságot, naplózót, üzenetet és ellenőrzött vagy generált `correlationId`-t tartalmaznak. A filter az azonosítót az `X-Correlation-ID` fejlécben is visszaadja.

A Micrometer automatikusan rögzíti a HTTP-kérések számát, státuszát és késleltetését. A szolgáltatás-gauge-ok az aktív, egészséges, romlott állapotú és kiesett szolgáltatások számát mutatják. Emellett elérhetők a heartbeat-feldolgozás és a válaszidő időzítői, az állapotellenőrzés időtartama, az aktív incidensek száma és a webhook-kézbesítési hibák.

## SLI/SLO-mutatók és célértékek

- API rendelkezésre állása: `1 - (5xx válaszok / összes HTTP-válasz)` a tényleges API-kérésekből, az `/actuator` monitoringkérések kizárásával; a dashboardon 5 perces operatív nézet és gördülő 24 órás SLI is látható; célérték: 99,5%.
- Végpont rendelkezésre állása: a backend health végpont és a frontend HTTP-próba sikeres aránya gördülő 24 órán; célérték: 99,5%.
- API-késleltetés: a HTTP-késleltetési hisztogramból számolt p95 kérésidő; az operatív nézet 5 perces, az SLI-panel gördülő 24 órás; célérték: 500 ms alatt.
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

## Folyamatos, 24 órás SLO-minta

A Compose-környezet Blackbox Exportere 15 másodpercenként HTTP-próbát végez a backend health végpontján és a frontend gyökéroldalán. A Prometheus 15 másodpercenként értékeli ki a szabályt, amely a sikertelen probe scrape-eket is hibának számítja. A gördülő 24 órás elérhetőségi SLI a `serviceops:probe_success` idősorból készül; a Grafana külön kijelzi az elérhetőséget és a lefedett órákat. Az API-kérések 5xx-aránya és p95 késleltetése külön, az `/actuator` monitoringkérések nélküli tényleges alkalmazáskérésekből számított 24 órás panelen szerepel. A health-végpont próbája nem helyettesíti a teljes felhasználói folyamat tesztjét.

A Prometheus 15 napos megőrzést és névvel ellátott Docker-kötetet használ, így a mérési adatok egy Prometheus-konténer újralétrehozása után is megmaradnak. A 24 órás mintát a monitorozó konfiguráció frissítése után kell kezdeni:

1. Futtasd: `docker compose up -d --wait blackbox-exporter prometheus`.
2. Ellenőrizd, hogy a Prometheus **Status → Targets** oldalán a `serviceops_probe` backend és frontend targetje is `UP`.
3. Hagyd futni a Docker Desktopot és a Compose-környezetet legalább 24 órán át. Ne töröld a `prometheus-data` kötetet (`docker compose down -v` törölné).
4. A Grafana ServiceOps-dashboard **HTTP probe coverage** paneljén várd meg, amíg mindkét targetnél legalább 24 óra adat látszik. Az alert csak mind a 5760 darab, 15 másodpercenkénti 24 órás kiértékelési pont meglétekor értékeli a 99,5%-os célt; hiányos mérési ablakból ne vonj le SLO-következtetést.
5. Ezután rögzítsd a két target tényleges elérhetőségi értékét, az API 5xx-alapú SLI-t és a p95-öt. Kérésforgalom nélkül az API-kérés SLI és p95 nem értékelhető; ilyenkor ne állítsd, hogy az SLO teljesült.

A 24 órás eredmény csak az adott helyi időszak bizonyítéka, nem hosszú távú vagy éles rendelkezésreállási garancia. A Prometheus named volume törlése elveszíti a helyi idősorokat; megőrzendő bizonyíték előtt exportáld a Grafana/Prometheus eredményt.

Az új, tartós mérési ablak 2026-12-12 14:40:26 CET-kor indult. Induláskor mind a frontend, mind a backend `probe_success=1` értéket adott. A 24 órás eredmény még függőben van; csak 2026-12-13 14:40:26 CET után, a Grafana lefedettségi panel és a 5760 kiértékelési pont ellenőrzésével rögzíthető.

## Élő Grafana-ellenőrzés

2026-12-12-én a helyi Grafana ServiceOps-dashboardja tényleges metrikaadatokat jelenített meg. A fenti Prometheus-lekérdezésekkel számszerű SLI/SLO-mintát is rögzítettünk; ez a rövid mérési ablak nem bizonyít hosszú távú célérték-teljesülést. Külön képernyőkép nem került megőrzésre.

## Élő Kind-ellenőrzés

2026-12-12-én a helyi Kind-klaszter metrics-server szolgáltatása CPU-metrikát adott a backend HPA-nak (`5%/70%` célérték), a Prometheus target és a Grafana health végpont ellenőrzése mellett. Ugyanezen a napon egy frissen létrehozott Kind `v1.37.0` klaszteren lefuttattuk a `scripts/setup-kind-metrics-server.ps1` szkriptet: telepítette a rögzített metrics-server `v0.9.1` kiadást, beállította a helyi TLS-kerülőutat, és a `kubectl top nodes` CPU- és memóriaadatokat adott vissza. A próbához létrehozott klasztert a teszt után töröltük; a szkript meglévő `serviceops-lab` klaszteren történő ismételt futtatása is sikeres volt. A Kind kubelet-tanúsítványának hiányzó IP SAN-ja miatt a helyi laborban szükség van a `--kubelet-insecure-tls` argumentumra. Ez csak izolált fejlesztői laborban elfogadható; éles környezetben megfelelő kubelet-tanúsítványt kell beállítani, és tilos ezt a kerülőutat használni.
