package si.um.feri.stroski.controllers;

import org.springframework.data.domain.Sort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import si.um.feri.stroski.models.Kategorija;
import org.springframework.http.HttpStatus;
import si.um.feri.stroski.repositories.KategorijaRepository;
import si.um.feri.stroski.repositories.StrosekRepository; // NOVO
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@CrossOrigin(origins="*")
@RequestMapping("/kategorije")
public class KategorijaController {

    @Autowired
    private KategorijaRepository kategorijaRepository;

    @Autowired
    private StrosekRepository strosekRepository;

    @GetMapping
    public List<Kategorija> vrniVseKategorije(){
        return kategorijaRepository.findAll(Sort.by("naziv"));
    }

    @PostMapping
    public Kategorija novaKategorija(@RequestBody Kategorija kategorija) {
        String naziv = "";
        if (kategorija.getNaziv() != null) {
            naziv = kategorija.getNaziv();
        }
        naziv = naziv.trim();

        if (naziv.isEmpty() || naziv.length() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Ime kategorije ne sme biti prazno ali daljše od 30 črk."
            );
        }

        Optional<Kategorija> obstojeca = kategorijaRepository.findByNazivIgnoreCase(naziv);
        if (obstojeca.isPresent()) {
            return obstojeca.get();
        }

        return kategorijaRepository.save(new Kategorija(naziv));
    }

    @PutMapping("/{id}")
    public Kategorija preimenujKategorijo(@PathVariable Long id, @RequestBody Kategorija podatki) {
        String novoIme = podatki.getNaziv() == null ? "" : podatki.getNaziv().trim();
        if (novoIme.isEmpty() || novoIme.length() > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Ime kategorije ne sme biti prazno ali daljše od 30 črk.");
        }

        Kategorija kategorija = kategorijaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kategorija ne obstaja."));

        Optional<Kategorija> enaka = kategorijaRepository.findByNazivIgnoreCase(novoIme);
        if (enaka.isPresent() && !enaka.get().getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kategorija s tem imenom že obstaja.");
        }

        strosekRepository.prenesiStroske(kategorija.getNaziv(), novoIme);
        kategorija.setNaziv(novoIme);
        return kategorijaRepository.save(kategorija);
    }
    
    @DeleteMapping("/{id}")
    public void izbrisiKategorijo(@PathVariable Long id) {
        Kategorija kategorija = kategorijaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kategorija ne obstaja."));
        if (strosekRepository.existsByKategorija(kategorija.getNaziv())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kategorija ima stroške.");
        }
        kategorijaRepository.deleteById(id);
    }
}