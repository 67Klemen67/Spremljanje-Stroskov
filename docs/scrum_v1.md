# Scrum v1 – Statistične analize porabe

## US-SCRUM-01: Statistične analize porabe po časovnih obdobjih, kategorijah in mesecih

**Člani skupine:** Semir Slamar, Klemen Skuhala, Jan Pečnik  
**Prioriteta:** Visoka  
**Skupna ocena zahtevnosti:** 19 Story Points  
**GitHub Project (agilna tabla):** [Scrum v1 – Agilna tabla](https://github.com/users/67Klemen67/projects/1)  
**Glavni GitHub Issue:** [#20 – US-SCRUM-01](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/20)

---

### Uporabniška zgodba

Kot uporabnik želim pregledovati statistične analize svoje porabe za različna časovna obdobja ter primerjati porabo med kategorijami in meseci, da lahko prepoznam svoje finančne navade.

### Opis in obseg

Funkcionalnost nadgradi obstoječo aplikacijo za spremljanje stroškov (vključno z obstoječim pregledom `US-SEM-02`) tako, da stroškom doda datum nastanka (`datum`) in uporabniku omogoči statistično analizo porabe za poljubno ali prednastavljeno časovno obdobje (`od`–`do`).

Uporabnik na strani za statistično analizo prejme:
- **povzetek obdobja:** skupno porabo (`€`), povprečno mesečno porabo (`€`) in kategorijo z največjo porabo,
- **primerjavo porabe med kategorijami:** padajoče razvrščen seznam in grafični prikaz porabe po kategorijah (znesek v `€` in odstotni delež `%`),
- **primerjavo porabe med meseci:** kronološki mesečni graf skupne porabe z absolutno (`€`) in relativno (`%`) spremembo glede na predhodni mesec.

**Predpostavke in meje obsega:**
- Entiteta `Strosek` je razširjena s poljem `datum` (`LocalDate`), ker prejšnji model stroška datuma ni vseboval.
- V obseg **ni vključen** izvoz statističnih poročil v PDF, napovedovanje prihodnjih stroškov ali podpora več valutam.

---

### Sprejemni kriteriji

1. **Given:** V bazi so zabeleženi stroški z različnimi datumi (npr. v februarju in marcu) in uporabnik je na pogledu za statistiko.  
   **When:** Uporabnik izbere prednastavljeno obdobje (zadnjih 30 dni, zadnjih 6 mesecev, zadnjih 12 mesecev) ali vnese veljaven datumski razpon `od`–`do`.  
   **Then:** Sistem posodobi vse kazalnike in grafe ter upošteva izključno stroške znotraj izbranega časovnega obdobja (vključno z mejnima datumoma).

2. **Given:** V izbranem obdobju sta v kategoriji »Hrana« stroška `12,50 €` in `7,50 €`, v kategoriji »Prevoz« pa strošek `10,00 €`.  
   **When:** Uporabnik odpre statistično analizo porabe.  
   **Then:** Sistem prikaže kategorije razvrščene padajoče po znesku (`Hrana: 20,00 € / 66,67 %`, `Prevoz: 10,00 € / 33,33 %`), skupna poraba je `30,00 €`, razmerja pa so prikazana tudi na grafu.

3. **Given:** V januarju je skupna poraba `100,00 €`, v februarju pa `125,00 €`, in izbrano obdobje zajema oba meseca.  
   **When:** Uporabnik pregleduje primerjavo porabe med meseci.  
   **Then:** Sistem na mesečnem grafu prikaže `100,00 €` za januar in `125,00 €` za februar ter izpiše spremembo `+25,00 €` (`+25,00 %`) glede na predhodni mesec.

4. **Given:** V izbranem obdobju obstaja vsaj en strošek.  
   **When:** Se statistična analiza naloži.  
   **Then:** Sistem prikaže povzetek obdobja: skupno porabo, povprečno mesečno porabo ter ime in znesek kategorije z največjo porabo.

5. **Given:** Uporabnik vnese neveljaven razpon datumov (datum `od` je kasnejši od datuma `do`) ali takšen zahtevek pride na zaledni REST API (`GET /statistika`).  
   **When:** Zaledje obdela zahtevek.  
   **Then:** Strežnik zavrne zahtevek s statusom `400 Bad Request` z opisom napake, obličje pa prikaže jasno opozorilo in ne prikaže neveljavnih podatkov.

6. **Given:** Za izbrano časovno obdobje v bazi ni nobenega stroška.  
   **When:** Uporabnik odpre ali osveži statistično analizo.  
   **Then:** Sistem prikaže sporočilo »Za izbrano obdobje ni zabeleženih stroškov.« in skupno porabo `0,00 €` brez napak v grafih.

7. **Given:** Zaledje ni dosegljivo ali vrne strežniško napako.  
   **When:** Uporabnik odpre statistično analizo.  
   **Then:** Sistem prikaže sporočilo o napaki in gumb »Poskusi znova«.

---

### Ocena specifikacije po okvirju EPIC

*Ročna ocena kakovosti specifikacije za izbrani dimenziji **P (Precise)** in **C (Compartmentalized)** po lestvici 1–5 (1 – sploh se ne strinjam, 2 – ne strinjam se, 3 – niti se strinjam niti se ne strinjam, 4 – strinjam se, 5 – popolnoma se strinjam).*

#### Dimenzija P – Precise

| Koda | Kriterij | Ocena (1–5) | Utemeljitev |
| --- | --- | :---: | --- |
| P1.1 | Declared Assumptions & Dependencies | 3 | V razdelku Opis in obseg sta jasno definirani predpostavki Strosek s poljem datum in nadgradnja obstoječega pregleda, manjka pa omemba obstoječih stroškov brez datuma. |
| P1.2 | Explicit Constraint & Scope Boundaries | 5 | Zapisano je kaj vse lahko uporabnik vidi na strani ter kaj v obseg ni vključeno |
| P1.3 | Requirement/Task-Level Dependency & Risk Traceability | 1 | Naloge med sebuj nimajo zapisanih odvisnosti ali tveganj.|
| P1.4 | Dependency Verification & Failure-Mode Handling | 4 | Pri sprejemnih kriterijih 5. in 7. opisujeta nedosegljiv razpon (bad request) in nedosegljiv backend, ampak ni obravnave starih podatkov brez datuma |
| P2.1 | Functional and User Requirement Coverage | 5 | Uporabniška zgodba vsebuje vse kar mora funkcija znati|
| P2.2 | Exceptional Behavior & Scope Definition | 4 | Manjka prikaz spremembe v % če je prejšnji mesec 0€. |
| P2.3 | Technical, Operational & Quality Constraints | 3 | Zapisane so uporabljene tehnologije, zahtev za hitrost in varnost pa ni |
| P2.4 | Dependency & Delivery Planning | 3 | Zapisane so naloge ter so ocenjene, manjka pa vrstni red in roki |
| P2.5 | Specification Completeness Management | 1 | Nikjer ne piše nič o tem, oz. ni nobenih vprašanj |

#### Dimenzija C – Compartmentalized

| Koda | Kriterij | Ocena (1–5) | Utemeljitev |
| --- | --- | :---: | --- |
| C1.1 | Behavioral Product Specification | 5 | Zgodba ter kriterji so jasno zapisani. |
| C1.2 | Separation of Product & Project Concerns | 4 | Sprejemni kriteriji, Github issues in Podrobnosti implementacije so ločeni ampak so v enem dokumentu |
| C1.3 | Traceable Transition to Implementation | 3 | Zgodba je povezana z nalogami, kriteriji pa ne |
| C2.1 | Technical Context & Implementation Foundations | 5 | Navedeni so Spring boot, React ter datoteke in razredi |
| C2.2 | Implementation Planning & Task Organization | 4 | Naloge imajo opis odgovornega člana ter story pointe, manjka pa vrstni red nalog |
| C2.3 | Requirements-to-Implementation Traceability | 2 | Med vsemi sprejemnimi kriteriji in nalogami, ni neposredne povezave (več kriterijo se pojavi v enih nalogah) |
| C2.4 | Implementation Data Models & Evolution Planning | 2 | Navedeni je polje za datum, manjka pa oblika JSON odgovora in obravnava starih stroškov, pri katerih še ni bilo vnosa datuma. |

**Povzetek EPIC ocene:**
Večina je bila 4,5. Dobro je opisan kontekst in tehnične lastnosti, najšibkejši so odvisnost, povezava kriterijev z nalogami ter povratne informacije.

---

### GitHub Issues, odgovorni člani in ocena zahtevnosti

*Zahtevnost nalog je ocenjena po metodi Planning Poker v enoti Story Points (lestvica 1–8).*

| GitHub Issue | Naloga | Odgovorni član | Ocena zahtevnosti |
| --- | --- | --- | :---: |
| [#21](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/21) | Zaledje in obličje: dodajanje polja `datum` entiteti `Strosek` | *(Jan Pečnik)* | 2 Story Points |
| [#22](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/22) | Zaledje: poizvedbe in REST API za statistično analizo porabe | *(Jan Pečnik)* | 5 Story Points |
| [#23](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/23) | Zaledje: testi za statistične izračune in validacijo datumov | *(Klemen Skuhala)* | 2 Story Points |
| [#24](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/24) | Obličje: stran za statistiko, izbira obdobja in povzetek kazalnikov | *(Klemen Skuhala)* | 3 Story Points |
| [#25](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/25) | Obličje: grafični prikaz primerjave porabe po kategorijah in mesecih | *(Semir Slamar)* | 5 Story Points |
| [#26](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/26) | Integracija, preverjanje sprejemnih kriterijev in dokumentacija `docs/scrum_v1.md` | *(Semir Slamar)* | 2 Story Points |
| | **Skupaj** | | **19 Story Points** |

---

### Podrobnosti implementacije

- **Zaledje (Spring Boot):**
  - Razširitev entitete `Strosek` (`models/Strosek.java`) s poljem `datum` (`LocalDate`), ker trenutni model stroška datuma še ne vsebuje.
  - Poizvedbe v `StrosekRepository` (`repositories/StrosekRepository.java`) za filtriranje stroškov po datumskem razponu `od`–`do`.
  - Kontroler `StatistikaController` (`controllers/StatistikaController.java`) z metodo `GET /statistika` (parametri `od`, `do`), ki izračuna skupno porabo, povprečno mesečno porabo, razdelitev po kategorijah (vsota in delež `%`) ter primerjavo po mesecih (vsota in sprememba `€` / `%`) ter vrne `400 Bad Request` ob neveljavnem obdobju.
- **Obličje (React):**
  - Razširitev obrazca v `frontend/src/App.jsx` z vnosnim poljem za datum (`<input type="date">`) in dodan gumb v navigaciji za pogled **Statistika**.
  - Nova komponenta `StatistikaStran` (`frontend/src/StatistikaStran.jsx`) z izbiro časovnega obdobja, povzetkom obdobja, grafičnim prikazom primerjave po kategorijah in po mesecih ter obravnavo stanj nalaganja, praznega obdobja in napake.
  - Grafični prikaz s knjižnico `recharts` (#25): komponenta `GrafKategorij` (krožni graf in padajoče razvrščena tabela porabe po kategorijah z zneskom v `€` in deležem v `%`) ter komponenta `GrafMesecev` (stolpični graf skupne porabe po mesecih in tabela z absolutno (`€`) in relativno (`%`) spremembo glede na predhodni mesec). Ob praznem obdobju se grafa ne izrišeta.
  - Integracija z zaledjem (#26): `StatistikaStran` kliče `GET /statistika?od=YYYY-MM-DD&do=YYYY-MM-DD`. Odgovor `400 Bad Request` prikaže opis napake iz zaledja (polje `napaka`) brez gumba »Poskusi znova«; nedosegljivo zaledje ali odgovor `5xx` prikaže sporočilo o napaki in gumb »Poskusi znova«. Odgovori starejših zahtevkov (hitro preklapljanje obdobij) se zavržejo, zato prikaz vedno ustreza zadnjemu izbranemu obdobju.
  - Popravek urejanja stroška v `App.jsx` (`handleEdit`): obrazec ob urejanju ohrani datum stroška.
- **Testiranje:** unit testi `StatistikaController` (JUnit 5 + Mockito, #23) za izračune in validacijo datumov.

---

### Preverjanje sprejemnih kriterijev

Preverjanje je potekalo v dveh korakih:
- **API:** zahtevki `curl` na `GET /statistika` s testnimi stroški, ki so bili po preverjanju izbrisani.
- **Obličje:** ročni pregled strani **Statistika** v brskalniku.

| SK | Testni podatki / postopek | Pričakovano | API | Obličje |
| :---: | --- | --- | :---: | :---: |
| 1 | Stroški 5 € (1. 5.) in 6 € (31. 5.) ter 1000 € (30. 4.) in 1000 € (1. 6.); razpon 1. 5.–31. 5.; preklop 30 dni / 6 mesecev / 12 mesecev | Upoštevana sta samo stroška znotraj razpona, vključno z mejnima datumoma (skupaj 11 €); kazalniki in grafi se posodobijo | ✅ (11,00 €) | |
| 2 | Hrana 12,50 € + 7,50 €, Prevoz 10,00 € | Hrana 20,00 € / 66,67 %, Prevoz 10,00 € / 33,33 %, skupaj 30,00 €, krožni graf | ✅ | |
| 3 | Januar skupaj 100,00 €, februar 125,00 € | Stolpca 100,00 € in 125,00 €, sprememba +25,00 € (+25,00 %) | ✅ | |
| 4 | Podatki iz SK2 | Skupna poraba 30,00 €, povprečna mesečna 30,00 €, največja kategorija Hrana (20,00 €) | ✅ | |
| 5 | `od` > `do` (v obrazcu in neposredno na API) | API: `400` z opisom napake; obličje: opozorilo, brez podatkov | ✅ (`400`) | |
| 6 | Razpon brez stroškov | »Za izbrano obdobje ni zabeleženih stroškov.«, skupna poraba 0,00 €, brez grafov in napak | ✅ (prazni seznami, 0,0) | |
| 7 | Zaustavljeno zaledje, nato ponovni zagon | Sporočilo o napaki in gumb »Poskusi znova«, ki po zagonu zaledja naloži podatke | — | |
