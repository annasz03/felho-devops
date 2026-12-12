# Katasztrófa-helyreállítás

Az adatbázis mentése a `pg_dump -Fc` paranccsal készül, egyedi formátumú, binárisbiztos dumpként, amelyet az alkalmazás adatbázis-konténeréből másolunk ki. A visszaállítás a `pg_restore --clean --if-exists` paranccsal történik; a helyi szkript a megfelelő mentések közül az utolsó 14 napét tartja meg.

Az eljárás kipróbálásához futtasd a `scripts/test-recovery.ps1` szkriptet. Ez egyedi nevű Compose-projektet és külön PostgreSQL-kötetet indít, a backenddel létrehozatja az adatbázissémát, majd leállítja a backendet. Ezután egyedi jelölőfelhasználót szúr be, mentést készít, törli a jelölőt (szimulált adatvesztés), visszaállítja a dumpot, és ellenőrzi, hogy a jelölő ismét megtalálható-e. Kilépéskor a teszt eltávolítja a saját kötetét és ideiglenes dumpját; soha nem a normál fejlesztői adatbázisba állít vissza.

Helyreállítási próba, 2026-12-12: **sikeres**. Az elkülönített Compose-projektben létrehoztunk egy egyedi jelölőfelhasználót, mentést készítettünk, töröltük a jelölőt, majd a PostgreSQL egyedi formátumú dumpjából visszaállítottuk. A teszt ellenőrizte, hogy a jelölő ismét megtalálható. A próba végén az ideiglenes adatbáziskötet és dump eltávolítása sikeres volt; a szokásos Compose-adatbázis és annak tartós kötete nem változott.

Kubernetes-visszaállításhoz használd a `kubectl rollout undo deployment/backend -n serviceops-production` és a `kubectl rollout undo deployment/frontend -n serviceops-production` parancsot. Élő klaszteren végrehajtott rollback ebből a helyi munkakönyvtárból nem történt. Az adatbázis-migrációknak legalább egy alkalmazásverzión keresztül visszafelé kompatibilisnek kell maradniuk; a jelenlegi V1 migrációhoz nincs visszafelé irányuló migráció.
