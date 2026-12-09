package si.um.feri.stroski.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import si.um.feri.stroski.models.Kategorija;
import si.um.feri.stroski.repositories.KategorijaRepository;
import si.um.feri.stroski.repositories.StrosekRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KategorijaControllerTest {

    @Mock
    private KategorijaRepository kategorijaRepository;

    @Mock
    private StrosekRepository strosekRepository;

    @InjectMocks
    private KategorijaController kategorijaController;

    private Kategorija hrana;

    @BeforeEach
    void pripraviPodatke() {
        hrana = new Kategorija("Hrana");
        hrana.setId(1L);
    }

    // Pozitiven test: Validno ime je obrezano in shranjeno
    @Test
    @DisplayName("POST /kategorije shrani novo kategorijo in odstrani presledke okoli imena")
    void novaKategorija_veljavnoIme_shraniKategorijo() {
        when(kategorijaRepository.findByNazivIgnoreCase("Prevoz")).thenReturn(Optional.empty());
        when(kategorijaRepository.save(any(Kategorija.class))).thenAnswer(inv -> inv.getArgument(0));

        Kategorija rezultat = kategorijaController.novaKategorija(new Kategorija("  Prevoz  "));

        assertEquals("Prevoz", rezultat.getNaziv());
        verify(kategorijaRepository, times(1)).save(any(Kategorija.class));
    }

    // Pozitiven test: preimenovanje spremeni ime in prenese stroške na novo ime
    @Test
    @DisplayName("PUT /kategorije/{id} preimenuje kategorijo in prenese njene stroške")
    void preimenujKategorijo_veljavnoIme_preimenujeInPreneseStroske() {
        when(kategorijaRepository.findById(1L)).thenReturn(Optional.of(hrana));
        when(kategorijaRepository.findByNazivIgnoreCase("Živila")).thenReturn(Optional.empty());
        when(kategorijaRepository.save(hrana)).thenReturn(hrana);

        Kategorija rezultat = kategorijaController.preimenujKategorijo(1L, new Kategorija("Živila"));

        assertEquals("Živila", rezultat.getNaziv());
        verify(strosekRepository, times(1)).prenesiStroske("Hrana", "Živila");
    }

    // Negativen test: prazno ime (samo presledki) mora vrniti napako 400
    @Test
    @DisplayName("POST /kategorije zavrne prazno ime s 400 Bad Request")
    void novaKategorija_praznoIme_vrzeBadRequest() {
        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> kategorijaController.novaKategorija(new Kategorija("   ")));

        assertEquals(HttpStatus.BAD_REQUEST, napaka.getStatusCode());
        verify(kategorijaRepository, never()).save(any());
    }

    // Negativen test: kategorije, ki ima stroške, ni dovoljeno izbrisati (napaka 409)
    @Test
    @DisplayName("DELETE /kategorije/{id} zavrne brisanje kategorije, ki ima stroške (409 Conflict)")
    void izbrisiKategorijo_imaStroske_vrzeConflict() {
        when(kategorijaRepository.findById(1L)).thenReturn(Optional.of(hrana));
        when(strosekRepository.existsByKategorija("Hrana")).thenReturn(true);

        ResponseStatusException napaka = assertThrows(ResponseStatusException.class,
                () -> kategorijaController.izbrisiKategorijo(1L));

        assertEquals(HttpStatus.CONFLICT, napaka.getStatusCode());
        verify(kategorijaRepository, never()).deleteById(any());
    }
}