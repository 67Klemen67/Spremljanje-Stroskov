# Poročilo o enotnem testiranju (Unit testi)

To poročilo povzema enotne teste (unit teste) za zaledni del aplikacije **Spremljanje stroškov** (Spring Boot, JUnit 5 in Mockito). Enotni testi preverjajo delovanje poslovne logike in REST kontrolerjev izolirano (z uporabo mock repozitorijev), zato za izvedbo ne potrebujejo zagnane podatkovne baze.

## Razdelitev odgovornosti po članih skupine

| Član skupine | Testirana funkcionalnost | Testna datoteka | Število testov |
|---|---|---|---|
| **Klemen Skuhala** | Nastavitev in pridobivanje mesečnega proračuna (`ProracunController`) | `backend/stroski/src/test/java/si/um/feri/stroski/controllers/ProracunControllerTest.java` | 6 testnih metod (10 testnih primerov) |
| **Jan Pečnik** | Upravljanje kategorij (`KategorijaController`) | `backend/stroski/src/test/java/si/um/feri/stroski/controllers/KategorijaControllerTest.java` | 4 testne metode (2 pozitivni, 2 negativni) |
| **Semir Slamar** | Pregled porabe po kategorijah (`PregledController`) | `backend/stroski/src/test/java/si/um/feri/stroski/controllers/PregledControllerTest.java` | 5 testnih metod (7 testnih primerov; 2 pozitivni, 3 negativni/robni) |

---

## 1. Opis testov – Klemen Skuhala (`ProracunControllerTest`)

Pri pisanju testov za funkcionalnost nastavljanja in posodabljanja mesečnega proračuna (PU-03 / `US-KLE-02`) so bile uporabljene naslednje JUnit 5 in Mockito anotacije: `@ExtendWith`, `@BeforeEach`, `@Test`, `@DisplayName`, `@ParameterizedTest`, `@ValueSource`, `@Mock` in `@InjectMocks`.

### Pregled posameznih testov

1. **`vrniProracun_koObstaja_vrneOkInProracun`** *(pozitiven scenarij)*
   - **Kaj preizkuša:** Preveri, da klic `GET /proracun` za veljavno obdobje, ki ima shranjen proračun, vrne HTTP status `200 OK` ter pravilen objekt `Proracun` (znesek, začetek in konec obdobja).
   - **Zakaj je pomemben:** Zagotavlja pravilno branje nastavljenega proračuna za prikaz na obličju.

2. **`vrniProracun_koNeObstaja_vrneNotFound`** *(negativen / robni scenarij)*
   - **Kaj preizkuša:** Preveri, da `GET /proracun` vrne HTTP status `404 Not Found` brez telesa, če za izbrani mesec proračun še ni nastavljen.
   - **Zakaj je pomemben:** Obličje (`ProracunStran`) status `404` uporablja za razlikovanje med nenaseljenim obdobjem in dejansko strežniško napako.

3. **`vrniProracun_neveljavnoObdobje_vrneBadRequest`** *(negativen scenarij)*
   - **Kaj preizkuša:** Preveri, da kontroler zavrne zahtevek z obrnjenim obdobjem (`konec` pred `zacetek`) s statusom `400 Bad Request` in sporočilom o napaki ter pri tem sploh ne kliče repozitorija (`verifyNoInteractions`).
   - **Zakaj je pomemben:** Preprečuje nepotrebne poizvedbe nad bazo pri neveljavnih vhodnih parametrih.

4. **`shraniProracun_novZapis_ustvariInVrneOk`** *(pozitiven scenarij)*
   - **Kaj preizkuša:** Preveri ustvarjanje novega zapisa proračuna prek `PUT /proracun`, ko zapis za izbrano obdobje še ne obstaja, in potrdi klic `save(...)`.
   - **Zakaj je pomemben:** Potrjuje osnovni tok shranjevanja prvega proračuna za določen mesec.

5. **`shraniProracun_obstojeciZapis_posodobiZnesekInOhraniId`** *(pozitiven scenarij)*
   - **Kaj preizkuša:** Preveri, da ponovno shranjevanje proračuna za isto obdobje prepiše znesek na obstoječem zapisu in ohrani njegov obstoječi `id`.
   - **Zakaj je pomemben:** Zagotavlja idempotentnost operacije `PUT` in preprečuje podvajanje zapisov za isti mesec v bazi.

6. **`shraniProracun_neveljavenZnesek_vrneBadRequest`** *(negativen scenarij – parametrizirani test)*
   - **Kaj preizkuša:** Z anotacijama `@ParameterizedTest` in `@ValueSource` preizkusi 5 različnih neveljavnih zneskov (`0.0`, `-0.01`, `-150.0`, `Double.NaN`, `Double.POSITIVE_INFINITY`) in preveri, da kontroler za vse vrne `400 Bad Request` ter nikoli ne pokliče repozitorija.
   - **Zakaj je pomemben:** Ščiti integriteto podatkovne baze pred neveljavnimi vrednostmi tudi pri neposrednih klicih REST API-ja mimo uporabniškega vmesnika.

### Analiza uspešnosti testov (Klemen Skuhala)
Vseh 6 testnih metod (skupaj 10 testnih primerov) je bilo uspešno izvedenih (`Tests run: 10, Failures: 0, Errors: 0`). Testi so potrdili, da strežniška validacija v `ProracunController` pravilno lovi robne in neveljavne vrednosti (`0`, negativni zneski, `NaN`, `Infinity`, obrnjena obdobja) ter da posodabljanje proračuna ne ustvarja podvojenih zapisov. Pri izvajanju testov v kontrolerju niso bile odkrite kritične napake v kodi; testi pa so omogočili jasno verifikacijo, da se ob neveljavnih zahtevkih dostop do baze sploh ne sproži.

---

## 2. Opis testov – Jan Pečnik (`KategorijaControllerTest`)

Testi preverjajo upravljanje kategorij (PU-02): dodajanje, preimenovanje in brisanje. Uporabljene anotacije: `@ExtendWith`, `@BeforeEach`, `@Test`, `@DisplayName`, `@Mock` in `@InjectMocks`. Oba repozitorija (`KategorijaRepository`, `StrosekRepository`) sta zamenjana z Mockito mock objektoma, zato testi ne potrebujejo baze.

### Pregled posameznih testov

1. **`novaKategorija_veljavnoIme_shraniKategorijo`** *(pozitiven scenarij)*
   - **Kaj preizkuša:** Veljavno ime s presledki (`"  Prevoz  "`) se shrani brez presledkov.
   - **Zakaj je pomemben:** Preprečuje kategorije, ki se razlikujejo samo po presledkih.

2. **`preimenujKategorijo_veljavnoIme_preimenujeInPreneseStroske`** *(pozitiven scenarij)*
   - **Kaj preizkuša:** Preimenovanje `Hrana` v `Živila` spremeni ime in prenese stroške na novo ime (`prenesiStroske`).
   - **Zakaj je pomemben:** Kategorija je pri stroških shranjena kot besedilo, zato bi brez prenosa stroški ostali vezani na staro ime.

3. **`novaKategorija_praznoIme_vrzeBadRequest`** *(negativen scenarij)*
   - **Kaj preizkuša:** Ime iz samih presledkov vrne napako `400 Bad Request`, v bazo se ne shrani nič.
   - **Zakaj je pomemben:** Validacija na zaledju deluje tudi, če nekdo API kliče mimo uporabniškega vmesnika.

4. **`izbrisiKategorijo_imaStroske_vrzeConflict`** *(negativen scenarij)*
   - **Kaj preizkuša:** Kategorije s stroški ni mogoče izbrisati: vrne `409 Conflict`, `deleteById` se ne pokliče.
   - **Zakaj je pomemben:** Preprečuje stroške, ki bi kazali na neobstoječo kategorijo.

### Analiza uspešnosti testov
Vsi 4 testi so bili uspešni (`Tests run: 4, Failures: 0, Errors: 0`). V `KategorijaController` niso bile odkrite napake: validacija imena, prenos stroškov pri preimenovanju in zaščita pred brisanjem kategorije s stroški delujejo pravilno.

Pri zagonu vseh testov (`mvnw test`) je bilo ugotovljeno, da privzeti test `StroskiApplicationTests.contextLoads` pade, če PostgreSQL baza (Docker) ni zagnana, ker zažene celotno aplikacijo. Unit testi z mock repozitoriji delujejo tudi brez baze, kar potrjuje, da so pravilno izolirani. Pred zagonom vseh testov je zato treba zagnati bazo (`docker compose up -d`).
---

## 3. Opis testov – Semir Slamar (`PregledControllerTest`)

Testi preverjajo pregled porabe po kategorijah (`GET /pregled/poraba`). Kontroler prebere vse stroške, jih sešteje po kategorijah, razvrsti od največje porabe navzdol (pri enakem znesku abecedno) in za vsako kategorijo izračuna delež skupne porabe v odstotkih. Uporabljene anotacije: `@ExtendWith`, `@Test`, `@DisplayName`, `@ParameterizedTest`, `@NullSource`, `@ValueSource`, `@Mock` in `@InjectMocks`. `StrosekRepository` je zamenjan z Mockito mock objektom, zato testi ne potrebujejo baze.

### Pregled posameznih testov

1. **`vrniPorabo_vecStroskov_sestejePoKategorijahInRazvrsti`** *(pozitiven scenarij)*
   - **Kaj preizkuša:** Štirje stroški v treh kategorijah (Hrana 30 + 20, Prevoz 25, Zabava 25). Preveri, da so zneski pravilno sešteti (Hrana = 50), da je vrstni red Hrana, Prevoz, Zabava (pri enakem znesku abecedno) in da so deleži 50 %, 25 % in 25 %. Preveri tudi, da se repozitorij pokliče natanko enkrat.
   - **Zakaj je pomemben:** To je glavna naloga funkcionalnosti; obličje (`PorabaPoKategorijahStran`) prikaže podatke v vrstnem redu in z deleži, ki jih vrne zaledje.

2. **`vrniPorabo_kategorijaSPresledki_zdruziVIstoKategorijo`** *(pozitiven scenarij)*
   - **Kaj preizkuša:** Stroška s kategorijama `"Hrana"` in `"  Hrana  "` se združita v eno kategorijo `Hrana` z vsoto 5,0 in deležem 100 %.
   - **Zakaj je pomemben:** Preprečuje, da bi se ista kategorija v pregledu pojavila večkrat samo zaradi presledkov.

3. **`vrniPorabo_brezKategorije_uvrstiVBrezKategorije`** *(negativen/robni scenarij, parametrizirani test)*
   - **Kaj preizkuša:** Z anotacijami `@ParameterizedTest`, `@NullSource` in `@ValueSource` preizkusi tri neveljavne vrednosti kategorije (`null`, `""`, `"   "`) in preveri, da se strošek v vseh primerih uvrsti v kategorijo `Brez kategorije`.
   - **Zakaj je pomemben:** Strošek brez kategorije ne sme povzročiti napake (`NullPointerException`) ali se izgubiti iz pregleda; njegov znesek mora biti še vedno upoštevan v skupni porabi.

4. **`vrniPorabo_niStroskov_vrnePrazenSeznam`** *(negativen scenarij)*
   - **Kaj preizkuša:** Če v bazi ni nobenega stroška, kontroler ne vrže izjeme (`assertDoesNotThrow`) in vrne prazen seznam (ne `null`).
   - **Zakaj je pomemben:** Nov uporabnik še nima stroškov; obličje mora v tem primeru dobiti prazen seznam in prikazati ustrezno sporočilo namesto napake.

5. **`vrniPorabo_vsiZneskiNic_delezJeNicInNeNaN`** *(negativen/robni scenarij)*
   - **Kaj preizkuša:** Če je skupna poraba 0 (vsi stroški imajo znesek 0), mora biti delež vsake kategorije 0 in ne `NaN`.
   - **Zakaj je pomemben:** Preveri zaščito pred deljenjem z nič. Vrednost `NaN` bi se na obličju prikazala kot napačen podatek ali pokvarila graf.

### Analiza uspešnosti testov (Semir Slamar)
Vseh 5 testnih metod (skupaj 7 testnih primerov) je bilo uspešnih (`Tests run: 7, Failures: 0, Errors: 0, Skipped: 0`). Testi so potrdili, da `PregledController` pravilno sešteva in razvršča porabo, pravilno obravnava stroške brez kategorije in prazno bazo ter da je izračun deleža zaščiten pred deljenjem z nič. Kritičnih napak v kodi testi niso odkrili, zato popravki niso bili potrebni.

Pri pisanju testov je bila opažena ena omejitev: združevanje kategorij razlikuje velike in male črke, zato bi se `"Hrana"` in `"hrana"` v pregledu prikazali kot dve ločeni kategoriji. Ker `KategorijaController` že preprečuje podvajanje kategorij ne glede na velikost črk (`findByNazivIgnoreCase`), se to v običajni uporabi ne bi smelo zgoditi; kodo smo zato pustili nespremenjeno.

---

## Zagon testov

V mapi `backend/stroski` zaženite:
```bash
./mvnw test