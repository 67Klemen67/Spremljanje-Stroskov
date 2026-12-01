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