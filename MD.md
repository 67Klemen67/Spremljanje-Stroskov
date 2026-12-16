# Scrum v1 – Statistične analize porabe

## US-SCRUM-01: Statistične analize porabe po časovnih obdobjih, kategorijah in mesecih

**Člani skupine:** Semir Slamar, Klemen Skuhala, Jan Pečnik  
**Prioriteta:** Visoka  
**Skupna ocena zahtevnosti:** *(vpišite vsoto po Planning Pokru)* Story Points  
**GitHub Project (agilna tabla):** *(prilepite URL do GitHub Project table)*

### Uporabniška zgodba

Kot uporabnik želim pregledovati statistične analize svoje porabe za različna časovna obdobja ter primerjati porabo med kategorijami in meseci, da lahko prepoznam svoje finančne navade.

### Opis in obseg

Funkcionalnost nadgradi obstoječi pregled porabe po kategorijah (`US-SEM-02`) tako, da stroškom doda datum nastanka ter uporabniku omogoči statistično analizo porabe za izbrano časovno obdobje (npr. zadnjih 30 dni, zadnjih 6 mesecev, zadnje leto ali poljuben razpon `od`–`do`).

Uporabnik na zaslonu za statistično analizo vidi:
- **ključne kazalnike obdobja:** skupno porabo (`€`), povprečno mesečno porabo (`€`) in kategorijo z največjo porabo,
- **primerjavo porabe med kategorijami:** seznam in grafični prikaz porabe po kategorijah (znesek v `€` in odstotni delež `%`), razvrščen padajoče po znesku,
- **primerjavo porabe med meseci:** mesečni grafični pregled skupne porabe skupaj z absolutno (`€`) in relativno (`%`) spremembo glede na predhodni mesec.

**Predpostavke in meje obsega:**
- Entiteta `Strosek` se razširi s poljem `datum` (`LocalDate`), pri čemer se obstoječim stroškom brez datuma dodeli privzeti datum ali pa se pri vnosu/urejanju stroška omogoči izbira datuma.
- V obseg **ni vključen** izvoz grafov v PDF, napovedovanje prihodnjih stroškov ali podpora več valutam.

### Sprejemni kriteriji

1. **Given:** V podatkovni bazi so zabeleženi stroški z različnimi datumi (npr. v februarju in marcu) in uporabnik je na strani za statistično analizo.  
   **When:** Uporabnik izbere prednastavljeno obdobje (npr. zadnjih 30 dni, zadnjih 6 mesecev, zadnjih 12 mesecev) ali ročno vnese veljaven datumski razpon `od`–`do`.  
   **Then:** Sistem posodobi vse kazalnike in grafe ter upošteva izključno stroške znotraj izbranega časovnega obdobja (vključno z mejnima datumoma).

2. **Given:** V izbranem obdobju sta v kategoriji »Hrana« stroška `12,50 €` in `7,50 €`, v kategoriji »Prevoz« pa strošek `10,00 €`.  
   **When:** Sistem naloži primerjavo porabe med kategorijami.  
   **Then:** Sistem prikaže kategorije razvrščene padajoče po znesku (`Hrana: 20,00 € / 66,67 %`, `Prevoz: 10,00 € / 33,33 %`), vsota kategorij se ujema s skupno porabo (`30,00 €`), podatki pa so prikazani tudi grafično.

3. **Given:** V januarju je skupna poraba `100,00 €`, v februarju pa `125,00 €`, in izbrano obdobje zajema oba meseca.  
   **When:** Uporabnik pregleduje mesečno primerjavo porabe.  
   **Then:** Sistem na mesečnem grafu prikaže `100,00 €` za januar in `125,00 €` za februar ter prikaže spremembo `+25,00 €` (`+25,00 %`) glede na predhodni mesec.

4. **Given:** V izbranem obdobju obstaja vsaj en strošek.  
   **When:** Se statistični pregled naloži.  
   **Then:** Sistem prikaže povzetek obdobja s skupno porabo, povprečno mesečno porabo ter imenom in zneskom kategorije z največjo porabo.

5. **Given:** Uporabnik je na strani za statistično analizo.  
   **When:** Vnese neveljaven razpon datumov (datum `od` je kasnejši od datuma `do`) in sproži pregled.  
   **Then:** Zaledje vrne status `400 Bad Request`, obličje pa prikaže jasno opozorilo o napaki in ne prikaže neveljavnih rezultatov.

6. **Given:** Za izbrano časovno obdobje v bazi ni nobenega stroška.  
   **When:** Sistem naloži statistično analizo.  
   **Then:** Sistem prikaže sporočilo »Za izbrano obdobje ni zabeleženih stroškov.« in skupno porabo `0,00 €` brez napak v grafih.

7. **Given:** Zaledje ni dosegljivo ali vrne strežniško napako.  
   **When:** Uporabnik odpre ali osveži statistični pregled.  
   **Then:** Obličje prikaže sporočilo o napaki in gumb »Poskusi znova«.

### Ocena specifikacije po okvirju EPIC

*Oceno sta člana/skupina izvedla ročno po lestvici 1–5 (1 = sploh se ne strinjam, 2 = ne strinjam se, 3 = niti se strinjam niti se ne strinjam, 4 = strinjam se, 5 = popolnoma se strinjam) za izbrani 2 dimenziji: **P (Precise)** in **C (Compartmentalized)**.*

#### Dimenzija P – Precise

| Koda | Kriterij | Ocena (1–5) | Utemeljitev |
| --- | --- | :---: | --- |
| P1.1 | Declared Assumptions & Dependencies | | |
| P1.2 | Explicit Constraint & Scope Boundaries | | |
| P1.3 | Requirement/Task-Level Dependency & Risk Traceability | | |
| P1.4 | Dependency Verification & Failure-Mode Handling | | |
| P2.1 | Functional and User Requirement Coverage | | |
| P2.2 | Exceptional Behavior & Scope Definition | | |
| P2.3 | Technical, Operational & Quality Constraints | | |
| P2.4 | Dependency & Delivery Planning | | |
| P2.5 | Specification Completeness Management | | |

#### Dimenzija C – Compartmentalized

| Koda | Kriterij | Ocena (1–5) | Utemeljitev |
| --- | --- | :---: | --- |
| C1.1 | Behavioral Product Specification | | |
| C1.2 | Separation of Product & Project Concerns | | |
| C1.3 | Traceable Transition to Implementation | | |
| C2.1 | Technical Context & Implementation Foundations | | |
| C2.2 | Implementation Planning & Task Organization | | |
| C2.3 | Requirements-to-Implementation Traceability | | |
| C2.4 | Implementation Data Models & Evolution Planning | | |

### GitHub Issues in podnaloge

*Ocenjevanje zahtevnosti je bilo izvedeno z metodo Planning Poker (enota: Story Points).*

| GitHub Issue | Naloga | Odgovorni član | Ocena zahtevnosti |
| --- | --- | --- | :---: |
| [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX) | Dodajanje datuma entiteti `Strosek` (backend + obrazec) | *(ime člana)* | *(SP)* |
| [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX) | Backend: agregacijske poizvedbe in REST API za statistiko | *(ime člana)* | *(SP)* |
| [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX) | Backend: testi za statistične izračune in validacijo | *(ime člana)* | *(SP)* |
| [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX) | Frontend: stran za statistiko, filtri obdobja in KPI povzetek | *(ime člana)* | *(SP)* |
| [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX) | Frontend: grafični prikaz porabe po kategorijah in po mesecih | *(ime člana)* | *(SP)* |
| [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX) | Integracija, ročno preverjanje AC in dokumentacija `scrum_v1.md` | *(ime člana)* | *(SP)* |

#### 1. Dodajanje datuma entiteti `Strosek` (backend + obrazec)

**Opis:** Razširi entiteto `Strosek` s poljem `datum` (`LocalDate`, privzeto današnji datum, če ni podan) in dodaj vnos datuma pri dodajanju/urejanju stroška v `App.jsx`.  
**Odgovorni član:** *(vpiši ime)*  
**Ocena zahtevnosti:** *(vpiši SP)*  
**GitHub Issue:** [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX)

#### 2. Backend: agregacijske poizvedbe in REST API za statistiko

**Opis:** Implementiraj poizvedbe v `StrosekRepository` in končno točko (npr. `GET /statistika?od=YYYY-MM-DD&do=YYYY-MM-DD`), ki vrne skupno porabo, povprečno mesečno porabo, razdelitev po kategorijah (zneski in deleži) ter mesečno porabo s spremembo glede na prejšnji mesec. Dodaj validacijo datumov (`400 Bad Request`, če je `od > do`).  
**Odgovorni član:** *(vpiši ime)*  
**Ocena zahtevnosti:** *(vpiši SP)*  
**GitHub Issue:** [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX)

#### 3. Backend: testi za statistične izračune in validacijo

**Opis:** Napiši JUnit teste za izračun porabe po kategorijah, primerjavo med meseci, prazno časovno obdobje in zavrnitev neveljavnega razpona datumov (`400`).  
**Odgovorni član:** *(vpiši ime)*  
**Ocena zahtevnosti:** *(vpiši SP)*  
**GitHub Issue:** [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX)

#### 4. Frontend: stran za statistiko, filtri obdobja in KPI povzetek

**Opis:** Dodaj novo stran za statistično analizo (ali nadgradi `PorabaPoKategorijahStran.jsx`) z izbiro prednastavljenih obdobij in razpona `od`–`do`, prikazom 3 ključnih kazalnikov ter stanji nalaganja, praznega obdobja in napake z gumbom »Poskusi znova«.  
**Odgovorni član:** *(vpiši ime)*  
**Ocena zahtevnosti:** *(vpiši SP)*  
**GitHub Issue:** [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX)

#### 5. Frontend: grafični prikaz porabe po kategorijah in po mesecih

**Opis:** Z grafično knjižnico (npr. `recharts` ali `chart.js`) implementiraj graf primerjave porabe med kategorijami (zneski in `%`) ter stolpični/črtni graf primerjave porabe med meseci s prikazom razlike (`€` in `%`).  
**Odgovorni član:** *(vpiši ime)*  
**Ocena zahtevnosti:** *(vpiši SP)*  
**GitHub Issue:** [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX)

#### 6. Integracija, ročno preverjanje AC in dokumentacija `scrum_v1.md`

**Opis:** Poveži obličje z zalednim API-jem, ročno preveri vse sprejemne kriterije (1–7) in dopolni razdelek »Podrobnosti implementacije« v `docs/scrum_v1.md`.  
**Odgovorni član:** *(vpiši ime)*  
**Ocena zahtevnosti:** *(vpiši SP)*  
**GitHub Issue:** [#XX](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/XX)

### Podrobnosti implementacije

*(Dopolnite med in po zaključku implementacije — sledi istemu formatu kot v `user-stories_v2.md`.)*

- **Zaledje (Spring Boot):**
  - Entiteta `Strosek` (`models/Strosek.java`) razširjena s poljem `datum` (`LocalDate`).
  - Repozitorij `StrosekRepository` razširjen s poizvedbami za filtriranje po datumskem razponu ter združevanje po kategorijah in mesecih.
  - Kontroler `StatistikaController` (`GET /statistika?od=...&do=...`) in pripadajoči DTO razredi za vračanje povzetka, kategorij in mesečne primerjave ter validacijo datumov (`400 Bad Request`).
- **Obličje (React):**
  - Nova/nadgrajena komponenta za statistično analizo (`frontend/src/...`) z izbiro obdobja, KPI karticami, grafoma primerjave po kategorijah in po mesecih ter obravnavo napak in praznega stanja.
  - Povezava v navigaciji v `frontend/src/App.jsx` ter polje za datum pri vnosu stroška.