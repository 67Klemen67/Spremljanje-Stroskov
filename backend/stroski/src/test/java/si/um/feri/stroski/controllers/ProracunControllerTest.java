package si.um.feri.stroski.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import si.um.feri.stroski.models.Proracun;
import si.um.feri.stroski.repositories.ProracunRepository;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Enotni testi (unit testi) za razred ProracunController.
 * Repozitorij ProracunRepository je zamenjan z Mockito mock objektom,
 * zato testi delujejo izolirano brez povezave s podatkovno bazo.
 */
@ExtendWith(MockitoExtension.class)
class ProracunControllerTest {

    @Mock
    private ProracunRepository proracunRepository;

    @InjectMocks
    private ProracunController proracunController;

    private LocalDate zacetek;
    private LocalDate konec;
    private Proracun obstojeciProracun;

    /**
     * Priprava skupnih testnih podatkov pred izvajanjem vsakega posameznega testa.
     */
    @BeforeEach
    void nastaviPodatke() {
        zacetek = LocalDate.of(2026, 12, 1);
        konec = LocalDate.of(2026, 12, 31);

        obstojeciProracun = new Proracun(500.0, zacetek, konec);
        obstojeciProracun.setId(1L);
    }

    /**
     * Pozitiven scenarij (GET /proracun):
     * Preveri, da kontroler vrne status 200 OK in pravilen objekt Proracun,
     * kadar zapis za izbrano obdobje v bazi obstaja.
     */
    @Test
    @DisplayName("GET /proracun vrne 200 OK in proračun, ko ta za obdobje obstaja")
    void vrniProracun_koObstaja_vrneOkInProracun() {
        when(proracunRepository.findByZacetekObdobjaAndKonecObdobja(zacetek, konec))
                .thenReturn(Optional.of(obstojeciProracun));

        ResponseEntity<?> odgovor = proracunController.vrniProracun(zacetek, konec);

        assertEquals(HttpStatus.OK, odgovor.getStatusCode());
        assertInstanceOf(Proracun.class, odgovor.getBody());
        Proracun rezultat = (Proracun) odgovor.getBody();
        assertEquals(500.0, rezultat.getZnesek());
        assertEquals(zacetek, rezultat.getZacetekObdobja());
        assertEquals(konec, rezultat.getKonecObdobja());
        verify(proracunRepository, times(1)).findByZacetekObdobjaAndKonecObdobja(zacetek, konec);
    }

    /**
     * Negativen/robni scenarij (GET /proracun):
     * Preveri, da kontroler vrne status 404 Not Found, kadar za izbrano
     * obdobje še ni shranjenega proračuna.
     */
    @Test
    @DisplayName("GET /proracun vrne 404 Not Found, ko proračun za obdobje ne obstaja")
    void vrniProracun_koNeObstaja_vrneNotFound() {
        when(proracunRepository.findByZacetekObdobjaAndKonecObdobja(zacetek, konec))
                .thenReturn(Optional.empty());

        ResponseEntity<?> odgovor = proracunController.vrniProracun(zacetek, konec);

        assertEquals(HttpStatus.NOT_FOUND, odgovor.getStatusCode());
        assertNull(odgovor.getBody());
        verify(proracunRepository, times(1)).findByZacetekObdobjaAndKonecObdobja(zacetek, konec);
    }

    /**
     * Negativen scenarij (GET /proracun):
     * Preveri, da kontroler zavrne zahtevek s statusom 400 Bad Request,
     * če je končni datum pred začetnim, in pri tem sploh ne kliče baze.
     */
    @Test
    @DisplayName("GET /proracun vrne 400 Bad Request, ko je konec obdobja pred začetkom")
    void vrniProracun_neveljavnoObdobje_vrneBadRequest() {
        LocalDate napacenKonec = LocalDate.of(2026, 11, 30);

        ResponseEntity<?> odgovor = proracunController.vrniProracun(zacetek, napacenKonec);

        assertEquals(HttpStatus.BAD_REQUEST, odgovor.getStatusCode());
        assertInstanceOf(Map.class, odgovor.getBody());
        Map<?, ?> telo = (Map<?, ?>) odgovor.getBody();
        assertEquals("Neveljavno časovno obdobje.", telo.get("napaka"));
        verifyNoInteractions(proracunRepository);
    }

    /**
     * Pozitiven scenarij (PUT /proracun - nov zapis):
     * Preveri, da kontroler ustvari in shrani nov proračun, kadar za izbrano
     * obdobje še ne obstaja, ter vrne status 200 OK.
     */
    @Test
    @DisplayName("PUT /proracun ustvari nov proračun, ko ta za obdobje še ne obstaja")
    void shraniProracun_novZapis_ustvariInVrneOk() {
        Proracun vhod = new Proracun(750.0, zacetek, konec);

        when(proracunRepository.findByZacetekObdobjaAndKonecObdobja(zacetek, konec))
                .thenReturn(Optional.empty());
        when(proracunRepository.save(any(Proracun.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> odgovor = proracunController.shraniProracun(vhod);

        assertEquals(HttpStatus.OK, odgovor.getStatusCode());
        assertInstanceOf(Proracun.class, odgovor.getBody());
        Proracun shranjen = (Proracun) odgovor.getBody();
        assertEquals(750.0, shranjen.getZnesek());
        assertEquals(zacetek, shranjen.getZacetekObdobja());
        assertEquals(konec, shranjen.getKonecObdobja());
        verify(proracunRepository, times(1)).save(any(Proracun.class));
    }

    /**
     * Pozitiven scenarij (PUT /proracun - posodobitev obstoječega zapisa):
     * Preveri, da kontroler pri ponovnem shranjevanju za isto obdobje posodobi
     * obstoječi objekt (ohrani isti ID) in ne ustvarja podvojenih zapisov.
     */
    @Test
    @DisplayName("PUT /proracun posodobi obstoječi proračun za isto obdobje brez podvajanja")
    void shraniProracun_obstojeciZapis_posodobiZnesekInOhraniId() {
        Proracun posodobitev = new Proracun(650.0, zacetek, konec);

        when(proracunRepository.findByZacetekObdobjaAndKonecObdobja(zacetek, konec))
                .thenReturn(Optional.of(obstojeciProracun));
        when(proracunRepository.save(obstojeciProracun))
                .thenReturn(obstojeciProracun);

        ResponseEntity<?> odgovor = proracunController.shraniProracun(posodobitev);

        assertEquals(HttpStatus.OK, odgovor.getStatusCode());
        assertInstanceOf(Proracun.class, odgovor.getBody());
        Proracun rezultat = (Proracun) odgovor.getBody();
        assertEquals(1L, rezultat.getId());
        assertEquals(650.0, rezultat.getZnesek());
        verify(proracunRepository, times(1)).save(obstojeciProracun);
    }

    /**
     * Negativen scenarij (PUT /proracun - parametrizirani test):
     * Za več različnih neveljavnih zneskov (0, negativna števila, NaN, neskončnost)
     * preveri, da kontroler vrne 400 Bad Request in ne shrani ničesar v bazo.
     */
    @ParameterizedTest(name = "Neveljaven znesek {0} vrne 400 Bad Request")
    @ValueSource(doubles = {0.0, -0.01, -150.0, Double.NaN, Double.POSITIVE_INFINITY})
    @DisplayName("PUT /proracun zavrne neveljavne zneske (<= 0, NaN, Infinity)")
    void shraniProracun_neveljavenZnesek_vrneBadRequest(double neveljavenZnesek) {
        Proracun neveljaven = new Proracun(neveljavenZnesek, zacetek, konec);

        ResponseEntity<?> odgovor = proracunController.shraniProracun(neveljaven);

        assertEquals(HttpStatus.BAD_REQUEST, odgovor.getStatusCode());
        assertInstanceOf(Map.class, odgovor.getBody());
        Map<?, ?> telo = (Map<?, ?>) odgovor.getBody();
        assertEquals("Znesek proračuna mora biti pozitivno število (večje od 0).", telo.get("napaka"));
        verifyNoInteractions(proracunRepository);
    }
}