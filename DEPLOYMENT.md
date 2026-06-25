# FONQL deployment: Android -> Render backend -> Oracle Autonomous Database

Ova verzija aplikacije ne izvršava SQL lokalno na telefonu. Android aplikacija šalje upit na javni HTTPS backend:

```text
Android aplikacija -> https://<render-servis>.onrender.com/api/query -> Oracle Autonomous Database
```

Oracle kredencijali se čuvaju samo kao environment varijable na Render-u. Android aplikacija ih ne sadrži.

## 1. Oracle Autonomous Database Always Free

1. Otvori Oracle Cloud konzolu.
2. Idi na `Oracle Database` -> `Autonomous Database`.
3. Izaberi `Create Autonomous Database`.
4. Izaberi workload koji ti odgovara, na primer `Transaction Processing`.
5. Uključi `Always Free`, ako je dostupno u tvom tenancy-ju i regionu.
6. Postavi admin lozinku i sačuvaj je van repozitorijuma.
7. Sačekaj da baza dobije status `Available`.

## 2. Korisnik STUDENT

U SQL Worksheet-u kao `ADMIN` napravi korisnika za aplikaciju:

```sql
CREATE USER STUDENT IDENTIFIED BY "PROMENI_OVU_LOZINKU";
GRANT CREATE SESSION TO STUDENT;
GRANT CREATE TABLE TO STUDENT;
GRANT CREATE VIEW TO STUDENT;
GRANT CREATE SEQUENCE TO STUDENT;
GRANT UNLIMITED TABLESPACE TO STUDENT;
```

Za produkciju koristi jaču lozinku i najmanje potrebne privilegije.

## 3. SQL skripta sa tabelama i podacima

Ako već imaš SQL skriptu za FONQL šemu:

1. U Oracle Cloud konzoli otvori Autonomous Database.
2. Otvori `Database Actions` -> `SQL`.
3. Prijavi se kao `STUDENT`.
4. Pokreni postojeću SQL skriptu za tabele i podatke.
5. Proveri da osnovne tabele postoje:

```sql
SELECT table_name
FROM user_tables
WHERE table_name IN ('STUDENT', 'NASTAVNIK', 'PREDMET', 'POLAGANJE');
```

## 4. JDBC connection string

Preferirani pristup je TLS JDBC URL bez wallet-a, ako je omogućen za tvoju Autonomous bazu i JDBC driver:

```text
jdbc:oracle:thin:@tcps://<host>:1522/<service_name>?ssl_server_dn_match=yes
```

Connection string pronađi u Oracle Cloud konzoli:

1. Otvori Autonomous Database instancu.
2. Izaberi `Database connection`.
3. Pogledaj `TLS` ili JDBC connection informacije.
4. Koristi servis koji odgovara aplikaciji, često `_low` ili `_medium`.

Ako tvoja baza zahteva wallet:

1. Preuzmi wallet iz Oracle Cloud konzole.
2. Ne commituj wallet u Git.
3. Na Render-u ga obezbedi kao mountovan secret/folder ili kroz mehanizam koji ne ulazi u repo.
4. U `DB_URL` koristi Oracle TNS_ADMIN parametar, na primer:

```text
jdbc:oracle:thin:@mydb_low?TNS_ADMIN=/etc/secrets/wallet
```

Alternativno možeš postaviti `JAVA_TOOL_OPTIONS` na Render-u, na primer:

```text
-Doracle.net.tns_admin=/etc/secrets/wallet
```

## 5. Render environment varijable

Na Render servisu postavi:

```text
DB_URL=jdbc:oracle:thin:@tcps://<host>:1522/<service_name>?ssl_server_dn_match=yes
DB_USERNAME=STUDENT
DB_PASSWORD=<lozinka korisnika STUDENT>
```

Render automatski postavlja `PORT`. Lokalno možeš koristiti `.env.example` kao šablon, ali ne upisuj prave tajne u Git.

## 6. Deploy backend-a na Render

Backend je u folderu `backend/`.

Opcija A: Render Blueprint

1. Pushuj repo na Git provider.
2. Na Render-u izaberi `New` -> `Blueprint`.
3. Izaberi repo.
4. Render će pročitati `render.yaml`.
5. Dodaj `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` kao tajne environment varijable.
6. Deployuj servis.

Opcija B: ručno Web Service

1. Izaberi `New` -> `Web Service`.
2. Runtime: `Docker`.
3. Root directory: `backend`.
4. Health check path: `/api/health`.
5. Dodaj environment varijable.
6. Deployuj servis.

## 7. Provera health endpoint-a

Kada Render deploy završi:

```bash
curl https://<render-servis>.onrender.com/api/health
```

Očekivani odgovor:

```json
{"status":"UP"}
```

## 8. Testiranje query endpoint-a

```bash
curl -X POST https://<render-servis>.onrender.com/api/query \
  -H "Content-Type: application/json" \
  -d '{"sql":"SELECT * FROM STUDENT"}'
```

Primer odgovora:

```json
{
  "columns": ["BROJINDEKSA", "IME", "PREZIME"],
  "rows": [["2023/0001", "Ana", "Anic"]],
  "rowCount": 1,
  "truncated": false
}
```

Ako Oracle vrati SQL grešku, backend vraća HTTP 400:

```json
{
  "message": "Greška u SQL upitu",
  "details": "ORA-00942: table or view does not exist"
}
```

## 9. Android BASE_URL

Render URL se menja u fajlu:

```text
app/src/main/java/com/kole/fonql/api/ApiConfig.kt
```

Zameni:

```kotlin
const val BASE_URL = "https://REPLACE_ME.onrender.com/"
```

sa stvarnim Render URL-om. URL mora da se završi kosom crtom `/`, jer Retrofit to zahteva.

Ne koristi `localhost`, `10.0.2.2` ili lokalnu IP adresu za produkciju.

## 10. Android build

Posle izmene `BASE_URL` pokreni:

```bash
./gradlew build
```

Za debug APK:

```bash
./gradlew :app:assembleDebug
```

## 11. Backend lokalni testovi i build

Iz root foldera:

```bash
cd backend
mvn test
mvn package
```

Bez Oracle konekcije možeš pokrenuti testove validatora. Za lokalno pokretanje backend-a moraš postaviti `DB_URL`, `DB_USERNAME` i `DB_PASSWORD`.

## 12. Bezbednosne napomene

- Android aplikacija ne sme sadržati Oracle kredencijale.
- Wallet fajlovi, sertifikati i privatni ključevi ne smeju biti commitovani.
- Backend dozvoljava samo jednu `SELECT` ili `WITH` read-only naredbu.
- Rezultat je ograničen na 500 redova.
- Query timeout je 10 sekundi.
