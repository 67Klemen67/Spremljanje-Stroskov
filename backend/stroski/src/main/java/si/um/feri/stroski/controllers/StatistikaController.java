package si.um.feri.stroski.controllers;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.um.feri.stroski.models.MesecnaPoraba;
import si.um.feri.stroski.models.PorabaPoKategoriji;
import si.um.feri.stroski.models.StatistikaOdgovor;
import si.um.feri.stroski.models.Strosek;
import si.um.feri.stroski.repositories.StrosekRepository;

import java.time.LocalDate;
import java.util.*;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/statistika")
public class StatistikaController {

    private final StrosekRepository strosekRepository;

    public StatistikaController(StrosekRepository strosekRepository) {
        this.strosekRepository = strosekRepository;
    }

    @GetMapping
    public ResponseEntity<?> vrniStatistiko(
            @RequestParam(name = "od", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @RequestParam(name = "do", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate doDatuma) {

        // 1. Preverjanje datumov
        if (od == null || doDatuma == null || doDatuma.isBefore(od)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("napaka", "Neveljavno časovno obdobje."));
        }

        List<Strosek> stroski = strosekRepository.findByDatumBetween(od, doDatuma);

        // 2. Če ni stroškov, vrni prazno statistiko
        if (stroski == null || stroski.isEmpty()) {
            return ResponseEntity.ok(new StatistikaOdgovor(
                    od, doDatuma, 0.0, 0.0, null, new ArrayList<>(), new ArrayList<>()
            ));
        }

        // 3. Seštevanje skupne porabe, porabe po kategorijah in po mesecih
        double skupnaPoraba = 0.0;
        Map<String, Double> poKategorijah = new HashMap<>();
        Map<String, Double> poMesecih = new TreeMap<>(); // TreeMap uredi mesece po vrsti (2026-01, 2026-02...)

        for (Strosek s : stroski) {
            double znesek = s.getZnesek();
            skupnaPoraba += znesek;

            String kategorija = s.getKategorija();
            if (kategorija == null || kategorija.isBlank()) {
                kategorija = "Brez kategorije";
            } else {
                kategorija = kategorija.trim();
            }
            poKategorijah.put(kategorija, poKategorijah.getOrDefault(kategorija, 0.0) + znesek);

            if (s.getDatum() != null) {
                String mesec = s.getDatum().toString().substring(0, 7); // npr. "2026-02"
                poMesecih.put(mesec, poMesecih.getOrDefault(mesec, 0.0) + znesek);
            }
        }

        // 4. Seznam po kategorijah + razvrstitev od največje do najmanjše
        List<PorabaPoKategoriji> rezultatKategorije = new ArrayList<>();
        for (Map.Entry<String, Double> vnos : poKategorijah.entrySet()) {
            double znesek = zaokrozi(vnos.getValue());
            double delez = skupnaPoraba == 0 ? 0.0 : zaokrozi(vnos.getValue() / skupnaPoraba * 100.0);
            rezultatKategorije.add(new PorabaPoKategoriji(vnos.getKey(), znesek, delez));
        }

        rezultatKategorije.sort((a, b) -> {
            int cmp = Double.compare(b.getSkupniZnesek(), a.getSkupniZnesek());
            if (cmp != 0) return cmp;
            return a.getKategorija().compareToIgnoreCase(b.getKategorija());
        });

        PorabaPoKategoriji najvecjaKategorija = rezultatKategorije.isEmpty() ? null : rezultatKategorije.get(0);

        // 5. Primerjava po mesecih (razlika v € in % glede na prejšjni mesec)
        List<MesecnaPoraba> rezultatMeseci = new ArrayList<>();
        Double prejsnji = null;

        for (Map.Entry<String, Double> vnos : poMesecih.entrySet()) {
            double trenutni = vnos.getValue();
            Double spremembaZnesek = null;
            Double spremembaOdstotek = null;

            if (prejsnji != null) {
                double razlika = trenutni - prejsnji;
                spremembaZnesek = zaokrozi(razlika);
                if (prejsnji != 0.0) {
                    spremembaOdstotek = zaokrozi(razlika / prejsnji * 100.0);
                }
            }

            rezultatMeseci.add(new MesecnaPoraba(
                    vnos.getKey(), zaokrozi(trenutni), spremembaZnesek, spremembaOdstotek
            ));
            prejsnji = trenutni;
        }

        // 6. Povprečna mesečna poraba
        double povprecnaMesecna = rezultatMeseci.isEmpty()
                ? 0.0
                : zaokrozi(skupnaPoraba / rezultatMeseci.size());

        return ResponseEntity.ok(new StatistikaOdgovor(
                od,
                doDatuma,
                zaokrozi(skupnaPoraba),
                povprecnaMesecna,
                najvecjaKategorija,
                rezultatKategorije,
                rezultatMeseci
        ));
    }

    private double zaokrozi(double vrednost) {
        return Math.round(vrednost * 100.0) / 100.0;
    }
}