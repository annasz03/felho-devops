# Biztonság

- A jelszavak tárolása BCrypt-hasheléssel történik.
- A JWT-k aláírt HMAC-tokenek, alapértelmezett lejáratuk egy óra.
- A védett API-k Bearer-tokent követelnek meg.
- A CRUD-műveleteknél az alkalmazás ellenőrzi a szolgáltatás tulajdonosát.
- A heartbeat API-khoz `X-Service-API-Key` szükséges.
- A szolgáltatás-API-kulcsok 256 véletlen bitből készülnek, az adatbázisban SHA-256 lenyomatként szerepelnek, az összehasonlításuk állandó idejű, és a felhasználó csak a létrehozáskor kapja meg a kulcsot. A kulcs nagy entrópiája miatt megfelelő a gyors hash; a felhasználói jelszavak továbbra is BCrypt-hasheltek.
- A kijelentkezés szándékosan állapotmentes: a kliens törli a tokent. A visszavonáshoz szerveroldali token-/jti-tiltólista kellene.
- A titkok környezeti változókból vagy Kubernetes Secret-hivatkozásokból érkeznek. A repositoryban tárolt értékek kizárólag példák.
- A repository tulajdonosa ellenőrizte, hogy a GitHub Secret Scanning jelenleg nem jelez feloldatlan riasztást. A `5864ea9` commitban a `README.md` fájlhoz korábban riasztás tartozott; a jelenlegi riasztási állapot önmagában nem bizonyítja, hogy az érték valódi volt-e, illetve hogy visszavonták-e a hozzá tartozó hitelesítőadatot.
- A helyi hitelesítőadatok egyszer generálódnak, ismételt inicializáláskor megmaradnak; a Compose által közzétett portok csak loopback interfészre kötnek, a Grafana adminjelszava pedig generált, nem közös alapértelmezett érték.
- A Trivy a fájlrendszert és a konténerképeket vizsgálja; a Syft CycloneDX JSON SBOM-ot állít elő.
- Éles környezetben a titkokat külső titokkezelőből vagy Sealed Secrets-megoldásból kell biztosítani, nem verziókezelt, sima szövegként.
- A CI Gitleaks-vizsgálatot futtat, és a Trivy fájlrendszer-/image-vizsgálatai hibával állnak le, ha javítatlan CRITICAL vagy HIGH találatot észlelnek. A CI része az `npm audit --audit-level=high` is. A jelenlegi audit nem jelez HIGH/CRITICAL npm-problémát, de közepes súlyosságú `glob`-tanácsokat jelez a Karma régi tesztfuttató-függőségében; a `glob` 15-re rögzítés megszakítja a Karma fájlkeresését. A magas súlyosságú ellenőrzési küszöböt tartsd meg, és a tesztfuttató cseréjekor vizsgáld felül ezt a függőséget.
