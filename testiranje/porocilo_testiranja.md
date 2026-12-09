# Poročilo o enotnem testiranju (Unit testi)

To poročilo povzema enotne teste (unit teste) za zaledni del aplikacije **Spremljanje stroškov** (Spring Boot, JUnit 5 in Mockito). Enotni testi preverjajo delovanje poslovne logike in REST kontrolerjev izolirano (z uporabo mock repozitorijev), zato za izvedbo ne potrebujejo zagnane podatkovne baze.

## Razdelitev odgovornosti po članih skupine

| Član skupine | Testirana funkcionalnost | Testna datoteka | Število testov |
|---|---|---|---|
| **Klemen Skuhala** | Nastavitev in pridobivanje mesečnega proračuna (`ProracunController`) | `backend/stroski/src/test/java/si/um/feri/stroski/controllers/ProracunControllerTest.java` | 6 testnih metod (10 testnih primerov) |
| **Jan Pečnik** | *(dopolni)* | *(dopolni)* | *(dopolni)* |
| **Semir Slamar** | *(dopolni)* | *(dopolni)* | *(dopolni)* |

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

## 2. Opis testov – Jan Pečnik
*(dopolni s svojimi testi in analizo)*

---

## 3. Opis testov – Semir Slamar
*(dopolni s svojimi testi in analizo)*

---

## Zagon testov

V mapi `backend/stroski` zaženite:
```bash
./mvnw test