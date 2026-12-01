# Uporabniške zgodbe (Vaja 8)

## US-KLE-02: Nastavitev in posodabljanje mesečnega proračuna (PU-03)

**Odgovorni član:** Klemen Skuhala  
**Prioriteta:** Visoka  
**Ocena zahtevnosti:** 5 Story Points  
**GitHub Issue:** [#17 – US-KLE-02: Nastavitev in posodabljanje mesečnega proračuna](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/17)

### Uporabniška zgodba

Kot uporabnik želim nastaviti in posodobiti mesečni proračun za izbrano obdobje, da si lahko določim zgornjo mejo porabe in kasneje spremljam, ali ostajam znotraj zadanega okvira.

### Sprejemni kriteriji

1. **Given:** Za izbrani mesec (npr. 2026-12) proračun še ni nastavljen in uporabnik je na pogledu za proračun.  
   **When:** Uporabnik vnese veljaven pozitiven znesek (npr. `500`) in klikne gumb "Shrani proračun".  
   **Then:** Sistem shrani proračun v podatkovno bazo, prikaže potrditev ter izpiše shranjeni znesek (`500.00 €`) tudi po ponovnem nalaganju strani.

2. **Given:** Za izbrani mesec je že shranjen proračun `500.00 €`.  
   **When:** Uporabnik znesek spremeni na `650` in klikne "Shrani proračun".  
   **Then:** Sistem posodobi obstoječi zapis proračuna za to obdobje (ne ustvari podvojitve) in prikaže novo vrednost `650.00 €`.

3. **Given:** Uporabnik na pogledu za proračun izbere drug mesec, za katerega proračun še ni določen.  
   **When:** Sistem naloži podatke za novo izbrano obdobje.  
   **Then:** Polje za znesek se izprazni in prikaže se obvestilo, da proračun za izbrano obdobje še ni nastavljen.

4. **Given:** Uporabnik je na pogledu za proračun.  
   **When:** Uporabnik vnese prazen znesek, `0` ali negativno število (npr. `-50`) in poskuša shraniti proračun.  
   **Then:** Sistem shranjevanje zavrne, prikaže jasno opozorilo o napaki in ohrani zadnjo veljavno vrednost v bazi.

5. **Given:** Na zaledni REST API (`PUT /proracun`) pride zahtevek z neveljavnim zneskom (`<= 0`) ali neveljavnim obdobjem (`konecObdobja` pred `zacetekObdobja`).  
   **When:** Zaledje obdela zahtevek.  
   **Then:** Strežnik zavrne shranjevanje in vrne status `400 Bad Request` z opisom napake.

### Podrobnosti implementacije

- **Zaledje (Spring Boot):**
  - Entiteta `Proracun` (`models/Proracun.java`) z atributi `id`, `znesek`, `zacetekObdobja` in `konecObdobja`.
  - Vmesnik `ProracunRepository` (`repositories/ProracunRepository.java`) z metodo `findByZacetekObdobjaAndKonecObdobja(LocalDate, LocalDate)`.
  - Kontroler `ProracunController` (`controllers/ProracunController.java`) na poti `/proracun` z metodama `GET /proracun` (pridobivanje proračuna za obdobje) in `PUT /proracun` (ustvarjanje ali posodabljanje proračuna s preverjanjem veljavnosti zneska in datumov).
- **Obličje (React):**
  - Nova komponenta `ProracunStran` (`frontend/src/ProracunStran.jsx`) z izbiro meseca (`<input type="month">`), poljem za znesek, validacijo vnosa ter prikazom shranjenega proračuna, napak in potrditev.
  - V `frontend/src/App.jsx` dodana preprosta navigacija za preklop med pogledoma **Stroški** in **Proračun**.

  ## US-JAN-02: Upravljanje kategorij

**Opis:** Kot administrator želim na posebni strani videti vse kategorije ter jih preimenovati ali izbrisati, da lahko popravim napačno poimenovane in odstranim nepotrebne kategorije.

**Odgovorni član:** Jan
**Ocenjena zahtevnost:** 3 story pointi (srednja, ~4 ure)
**Primer uporabe:** PU-02 Upravljanje kategorij (akter: Administrator)

### Sprejemni kriteriji
**Uspešni scenariji**
1. Ko odprem stran »Kategorije (admin)«, vidim seznam vseh kategorij, urejen po abecedi.
2. Ko kategorijo preimenujem v veljavno novo ime (npr. »Hrnaa« → »Hrana«), se novo ime prikaže na seznamu in pri vseh stroških, ki so imeli staro ime.
3. Ko kliknem »Izbriši« in potrdim, kategorija izgine s seznama.

**Scenariji napake / neveljavnega vnosa**
4. Če vnesem prazno ime ali ime, daljše od 30 znakov, strežnik vrne 400 in aplikacija prikaže sporočilo o napaki; ime ostane nespremenjeno.
5. Če vnesem ime, ki že obstaja (ne glede na velike/male črke), strežnik vrne 409; ime ostane nespremenjeno.
6. Če kategorija z danim id-jem ne obstaja, strežnik vrne 404.
7. Če pri brisanju kliknem »Prekliči«, se nič ne zgodi.

### Podrobnosti implementacije
- **Backend:** `KategorijaController`: `PUT /kategorije/{id}` (preimenujKategorijo) in `DELETE /kategorije/{id}` (izbrisiKategorijo), z validacijo in `ResponseStatusException` (400, 404, 409).
- `StrosekRepository.preimenujKategorijoVStroskih(staroIme, novoIme)`: JPQL `UPDATE`, ki posodobi kategorijo v obstoječih stroških.
- Popravek: `trim()` pri dodajanju kategorije.
- **Frontend:** nova komponenta `UpravljanjeKategorijStran.jsx` (seznam, gumba Preimenuj/Izbriši, prikaz napak) in gumb v navigaciji v `App.jsx`.

**GitHub Issue:** [#18](https://github.com/67Klemen67/Spremljanje-Stroskov/issues/18)