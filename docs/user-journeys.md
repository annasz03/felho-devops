# Felhasználói folyamatok

## 1. Regisztráció és szolgáltatás létrehozása
Előfeltétel: a frontend és a backend fut.
1. Regisztrálj egy felhasználót, majd jelentkezz be.
2. Nyisd meg a Services oldalt, és küldj be egy érvényes szolgáltatást.
Elvárt eredmény: a szolgáltatás megjelenik az irányítópulton, a rendszer pedig egyszer megmutatja az API-kulcsot.
Hibafolyamat: érvénytelen regisztrációs adat esetén a rendszer validációs hibát ad vissza.
Automatizált ellenőrzés: `e2e/tests/journeys.spec.ts` (Playwright).

## 2. Heartbeat, incidens és helyreállás
Előfeltétel: létezik szolgáltatás és hozzá tartozó API-kulcs.
1. Hagyd abba a heartbeatek küldését a beállított küszöbértéket meghaladó időre.
2. Várd meg az ütemezett állapotellenőrzést.
3. Küldj egészséges állapotú heartbeatet.
Elvárt eredmény: egy OPEN incidens jön létre; az érvényes heartbeat azonnal HEALTHY állapotúra állítja a szolgáltatást, és lezárja az incidenst.
Hibafolyamatok: hibás API-kulcsra 401-es válasz érkezik; az ismételt állapotellenőrzések nem nyitnak újabb aktív incidenseket.
Automatizált ellenőrzés: `backend/src/test/java/dev/serviceops/scheduled/HealthEvaluationSchedulerTest.java`, `backend/src/test/java/dev/serviceops/service/ServiceManagerTest.java`, valamint a Playwright helyreállítási esete.

## 3. Jogosulatlan kérés és újrapróbálkozás
1. Küldj heartbeatet hibás szolgáltatáskulccsal.
2. Ellenőrizd, hogy 401-es választ kapsz.
3. Próbáld újra a szolgáltatás érvényes kulcsával.
Elvárt eredmény: az elutasított kérés nem módosít heartbeat-adatot; az érvényes kérésre 202-es válasz érkezik.
Automatizált ellenőrzés: `e2e/tests/journeys.spec.ts`.
