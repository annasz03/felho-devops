# Katasztrófa-helyreállítás

Az adatbázis mentése a `pg_dump -Fc` paranccsal készül, egyedi formátumú, binárisbiztos dumpként, amelyet az alkalmazás adatbázis-konténeréből másolunk ki. A visszaállítás a `pg_restore --clean --if-exists` paranccsal történik; a helyi szkript a megfelelő mentések közül az utolsó 14 napét tartja meg.

Az eljárás kipróbálásához futtasd a `scripts/test-recovery.ps1` szkriptet. Ez egyedi nevű Compose-projektet és külön PostgreSQL-kötetet indít, a backenddel létrehozatja az adatbázissémát, majd leállítja a backendet. Ezután egyedi jelölőfelhasználót szúr be, mentést készít, törli a jelölőt (szimulált adatvesztés), visszaállítja a dumpot, és ellenőrzi, hogy a jelölő ismét megtalálható-e. Kilépéskor a teszt eltávolítja a saját kötetét és ideiglenes dumpját; soha nem a normál fejlesztői adatbázisba állít vissza.

Helyreállítási próba, 2026-12-12: **sikeres**. Az elkülönített Compose-projektben létrehoztunk egy egyedi jelölőfelhasználót, mentést készítettünk, töröltük a jelölőt, majd a PostgreSQL egyedi formátumú dumpjából visszaállítottuk. A teszt ellenőrizte, hogy a jelölő ismét megtalálható. A próba végén az ideiglenes adatbáziskötet és dump eltávolítása sikeres volt; a szokásos Compose-adatbázis és annak tartós kötete nem változott.

## Kubernetes-rollback Argo CD-vel

Argo CD által kezelt környezetben a visszaállítást a Gitben tárolt kívánt állapot módosításával kell végezni. A development példában a `kubernetes/overlays/development/kustomization.yaml` fájl mindkét `newTag` értékét állítsd egy korábban publikált image SHA-jára, majd csak ezt a fájlt commitold és pushold. Az Argo CD automatikus szinkronizálása végrehajtja a rolloutot; ellenőrizd a `Synced/Healthy` állapotot és mindkét deployment sikeres rolloutját. Ne használj közvetlen `kubectl rollout undo` parancsot, mert a `selfHeal` visszaállítaná a Gitben deklarált verziót.

A development overlay önálló módosítására a CI workflow `paths-ignore` szabálya miatt nem indul publikáló futás. A rollback commitba ezért ne tegyél más fájlt, mert egy általános `main` push új image-et publikálna és frissítené a development tagjeit. A próba után az eredeti SHA-kat egy második, külön commitban és pushban állítsd vissza, majd ismét várd meg az Argo CD egészséges állapotát.

Élő próba, 2026-12-12: a `0c26837d2eecaf0518b476d5c63e9d579b822032` commit a development backend és frontend image-tagjeit `0cdcbc144984b6feb7f571648e346181399019e8` értékre állította. Az Argo CD `Synced/Healthy` állapotot jelzett, mindkét deployment 2/2 replikával futott. A `78eb1ec4de3dbfcba0c7f3f1a2b1bb77be2dab86` commit ezután visszaállította a `0a4aec9219aca8ca2511b4b8d31c45a5a68022ec` tag-et; a szinkronizálás és mindkét rollout ismét sikeres lett. Ez development környezetben történt; staging- vagy production-klaszteren nem végeztünk rollback-próbát.

Az adatbázis-migrációknak legalább egy alkalmazásverzión keresztül visszafelé kompatibilisnek kell maradniuk; a jelenlegi V1 migrációhoz nincs visszafelé irányuló migráció.
