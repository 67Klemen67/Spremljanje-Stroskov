package si.um.feri.stroski.controllers;

import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import si.um.feri.stroski.models.Strosek;
import si.um.feri.stroski.repositories.StrosekRepository;

import java.time.LocalDate;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/stroski")
public class StrosekController {

    @Autowired
    private StrosekRepository strosekRepository;

    @PostMapping
    public Strosek dodajStrosek(@RequestBody Strosek strosek) {
        if (strosek.getDatum() == null) {
            strosek.setDatum(LocalDate.now());
        }
        return strosekRepository.save(strosek);
    }

    // 2. READ - Pridobivanje vseh stroškov z ISKANJEM in RAZVRŠČANJEM
    @GetMapping
    public List<Strosek> vrniVseStroske(
            @RequestParam(required = false) String iskanje,
            @RequestParam(required = false) String sortiranje) {

        Sort sort = Sort.unsorted();
        if ("znesekAsc".equals(sortiranje)) {
            sort = Sort.by(Sort.Direction.ASC, "znesek");
        } else if ("znesekDesc".equals(sortiranje)) {
            sort = Sort.by(Sort.Direction.DESC, "znesek");
        }

        if (iskanje != null && !iskanje.isEmpty()) {
            return strosekRepository.findByNazivContainingIgnoreCase(iskanje, sort);
        }

        return strosekRepository.findAll(sort);
    }

    @GetMapping("/{id}")
    public Strosek vrniStrosekPoId(@PathVariable Long id) {
        return strosekRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Strosek posodobiStrosek(@PathVariable Long id, @RequestBody Strosek posodobljenStrosek) {
        return strosekRepository.findById(id).map(obstojeci -> {
            obstojeci.setNaziv(posodobljenStrosek.getNaziv());
            obstojeci.setZnesek(posodobljenStrosek.getZnesek());
            obstojeci.setKategorija(posodobljenStrosek.getKategorija());
            if (posodobljenStrosek.getDatum() != null) {
                obstojeci.setDatum(posodobljenStrosek.getDatum());
            } else if (obstojeci.getDatum() == null) {
                obstojeci.setDatum(LocalDate.now());
            }
            return strosekRepository.save(obstojeci);
        }).orElse(null);
    }

    @DeleteMapping("/{id}")
    public void izbrisiStrosek(@PathVariable Long id) {
        strosekRepository.deleteById(id);
    }
}