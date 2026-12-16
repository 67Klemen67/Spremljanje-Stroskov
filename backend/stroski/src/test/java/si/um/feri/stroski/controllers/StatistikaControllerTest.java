package si.um.feri.stroski.controllers;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import si.um.feri.stroski.models.MesecnaPoraba;
import si.um.feri.stroski.models.PorabaPoKategoriji;
import si.um.feri.stroski.models.StatistikaOdgovor;
import si.um.feri.stroski.models.Strosek;
import si.um.feri.stroski.repositories.StrosekRepository;

/**
 * Unit testi za StatistikaController (GET /statistika).
 * Repozitorij je zamenjan z Mockito mock objektom, zato testi ne potrebujejo baze.
 */
@ExtendWith(MockitoExtension.class)
class StatistikaControllerTest {

    private static final double TOLERANCA = 0.001;
    private static final LocalDate OD = LocalDate.of(2026, 1, 1);
    private static final LocalDate DO = LocalDate.of(2026, 2, 28);

    @Mock
    private StrosekRepository strosekRepository;

    @InjectMocks
    private StatistikaController statistikaController;

    private Strosek strosek(double znesek, String kategorija, int mesec) {
        return new Strosek("Test", znesek, kategorija, LocalDate.of(2026, mesec, 10));
    }

    // Mock vrne podane stroške, metoda pa preveri status 200 in vrne telo odgovora
    private StatistikaOdgovor statistikaZa(Strosek... stroski) {
        when(strosekRepository.findByDatumBetween(OD, DO)).thenReturn(List.of(stroski));
        ResponseEntity<?> odgovor = statistikaController.vrniStatistiko(OD, DO);
        assertEquals(HttpStatus.OK, odgovor.getStatusCode());
        return (StatistikaOdgovor) odgovor.getBody();
    }

    @Test
    @DisplayName("Sešteje porabo po kategorijah, izračuna deleže in največjo kategorijo")
    void porabaPoKategorijah() {
        StatistikaOdgovor s = statistikaZa(
                strosek(12.5, "Hrana", 1), strosek(10.0, "Prevoz", 1), strosek(7.5, "Hrana", 1));

        PorabaPoKategoriji hrana = s.getPorabaPoKategorijah().get(0);
        PorabaPoKategoriji prevoz = s.getPorabaPoKategorijah().get(1);

        assertEquals(30.0, s.getSkupnaPoraba(), TOLERANCA);
        assertEquals("Hrana", hrana.getKategorija());
        assertEquals(20.0, hrana.getSkupniZnesek(), TOLERANCA);
        assertEquals(66.67, hrana.getDelez(), TOLERANCA);
        assertEquals("Prevoz", prevoz.getKategorija());
        assertEquals(33.33, prevoz.getDelez(), TOLERANCA);
        assertEquals("Hrana", s.getNajvecjaKategorija().getKategorija());
    }

    @Test
    @DisplayName("Izračuna mesečno razliko v evrih in odstotkih")
    void mesecnaPrimerjava() {
        StatistikaOdgovor s = statistikaZa(strosek(125.0, "Hrana", 2), strosek(100.0, "Hrana", 1));

        MesecnaPoraba januar = s.getMesecnaPoraba().get(0);
        MesecnaPoraba februar = s.getMesecnaPoraba().get(1);

        assertEquals("2026-01", januar.getMesec());
        assertNull(januar.getSpremembaZnesek());
        assertEquals("2026-02", februar.getMesec());
        assertEquals(25.0, februar.getSpremembaZnesek(), TOLERANCA);
        assertEquals(25.0, februar.getSpremembaOdstotek(), TOLERANCA);
        assertEquals(112.5, s.getPovprecnaMesecnaPoraba(), TOLERANCA);
    }

    @Test
    @DisplayName("Prazno obdobje vrne 0 in prazna seznama")
    void praznoObdobje() {
        StatistikaOdgovor s = statistikaZa();

        assertEquals(0.0, s.getSkupnaPoraba(), TOLERANCA);
        assertNull(s.getNajvecjaKategorija());
        assertTrue(s.getPorabaPoKategorijah().isEmpty());
        assertTrue(s.getMesecnaPoraba().isEmpty());
    }

    @Test
    @DisplayName("Neveljaven razpon (od > do) vrne 400")
    void neveljavenRazpon() {
        ResponseEntity<?> odgovor = statistikaController.vrniStatistiko(DO, OD);

        assertEquals(HttpStatus.BAD_REQUEST, odgovor.getStatusCode());
        verifyNoInteractions(strosekRepository);
    }
}
