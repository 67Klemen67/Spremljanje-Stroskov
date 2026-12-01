package si.um.feri.stroski.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import si.um.feri.stroski.models.Proracun;
import si.um.feri.stroski.repositories.ProracunRepository;

import java.time.LocalDate;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/proracun")
public class ProracunController {

    @Autowired
    private ProracunRepository proracunRepository;

    @GetMapping
    public ResponseEntity<?> vrniProracun(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate zacetek,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate konec) {

        if (zacetek == null || konec == null || konec.isBefore(zacetek)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("napaka", "Neveljavno časovno obdobje."));
        }

        return proracunRepository.findByZacetekObdobjaAndKonecObdobja(zacetek, konec)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<?> shraniProracun(@RequestBody Proracun proracun) {
        if (proracun == null || !Double.isFinite(proracun.getZnesek()) || proracun.getZnesek() <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("napaka", "Znesek proračuna mora biti pozitivno število (večje od 0)."));
        }

        if (proracun.getZacetekObdobja() == null || proracun.getKonecObdobja() == null
                || proracun.getKonecObdobja().isBefore(proracun.getZacetekObdobja())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("napaka", "Neveljavno časovno obdobje."));
        }

        Proracun zaShranjevanje = proracunRepository
                .findByZacetekObdobjaAndKonecObdobja(
                        proracun.getZacetekObdobja(),
                        proracun.getKonecObdobja()
                )
                .map(obstojeci -> {
                    obstojeci.setZnesek(proracun.getZnesek());
                    return obstojeci;
                })
                .orElseGet(() -> new Proracun(
                        proracun.getZnesek(),
                        proracun.getZacetekObdobja(),
                        proracun.getKonecObdobja()
                ));

        Proracun shranjen = proracunRepository.save(zaShranjevanje);
        return ResponseEntity.ok(shranjen);
    }
}