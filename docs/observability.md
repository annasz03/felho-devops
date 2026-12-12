# Megfigyelhetőség

A Spring Boot Actuator teszi elérhetővé az állapot- és Prometheus-metrikákat. A Prometheus 15 másodpercenként gyűjti a backend metrikáit. A Grafana Prometheus-adatforrással és előre beállított ServiceOps-dashboarddal indul. A naplók JSON-formátumúak; időbélyeget, súlyosságot, naplózót, üzenetet és ellenőrzött vagy generált `correlationId`-t tartalmaznak. A filter az azonosítót az `X-Correlation-ID` fejlécben is visszaadja.

A Micrometer automatikusan rögzíti a HTTP-kérések számát, státuszát és késleltetését. A szolgáltatás-gauge-ok az aktív, egészséges, romlott állapotú és kiesett szolgáltatások számát mutatják. Emellett elérhetők a heartbeat-feldolgozás és a válaszidő időzítői, az állapotellenőrzés időtartama, az aktív incidensek száma és a webhook-kézbesítési hibák.

## SLI/SLO-mutatók és célértékek

- API rendelkezésre állása: `1 - (5xx válaszok / összes HTTP-válasz)` az 5 perces Prometheus-ráta alapján; célérték: 99,5%.
- API-késleltetés: a HTTP-késleltetési hisztogramból számolt p95 kérésidő; célérték: 500 ms alatt.
- Incidensészlelés: a hiányzó heartbeat észlelése legfeljebb két beállított megfigyelési időközön belül.

A Prometheus-riasztási szabályok az API rendelkezésre állását, a p95-késleltetést és bármely szolgáltatás kiesését figyelik. A Prometheus kiértékeli a szabályokat, és megjeleníti a riasztások állapotát; Alertmanager-fogadó vagy kézbesítési útvonal nincs beállítva. Az értékek tényleges Prometheus-idősorokból származnak, nem előre beültetett alkalmazás-számlálókból. Új vagy helyi telepítésnél forgalomra és elegendő scrape-időre van szükség, mielőtt a ráták statisztikailag értelmezhetők; előzetes alapértékeket nem feltételezünk.
