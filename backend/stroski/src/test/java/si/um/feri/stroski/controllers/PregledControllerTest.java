package si.um.feri.stroski.controllers;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import si.um.feri.stroski.models.PorabaPoKategoriji;
import si.um.feri.stroski.models.Strosek;
import si.um.feri.stroski.repositories.StrosekRepository;

/**
 * Unit testi za PregledController (GET /pregled/poraba).
 * Repozitorij stroškov je zamenjan z Mockito mock objektom, zato testi ne potrebujejo baze.
 */
@ExtendWith(MockitoExtension.class)
class PregledControllerTest {

    private static final double TOLERANCA = 0.001;

    @Mock
    private StrosekRepository strosekRepository;

    @InjectMocks
    private PregledController pregledController;

    // Pozitiven test: zneski se seštejejo po kategorijah, rezultat je razvrščen padajoče po znesku
    // (pri enakem znesku abecedno), deleži v odstotkih pa so pravilno izračunani.
    @Test
    @DisplayName("GET /pregled/poraba sešteje stroške po kategorijah, jih razvrsti in izračuna deleže")
    void vrniPorabo_vecStroskov_sestejePoKategorijahInRazvrsti() {
        when(strosekRepository.findAll()).thenReturn(List.of(
                new Strosek("Kosilo", 30.0, "Hrana"),
                new Strosek("Zabava v kinu", 25.0, "Zabava"),
                new Strosek("Trgovina", 20.0, "Hrana"),
                new Strosek("Avtobus", 25.0, "Prevoz")
        ));

        List<PorabaPoKategoriji> rezultat = pregledController.vrniPorabo();

        assertEquals(3, rezultat.size());

        // Hrana ima največjo porabo (30 + 20 = 50), zato je prva
        assertEquals("Hrana", rezultat.get(0).getKategorija());
        assertEquals(50.0, rezultat.get(0).getSkupniZnesek(), TOLERANCA);
        assertEquals(50.0, rezultat.get(0).getDelez(), TOLERANCA);

        // Prevoz in Zabava imata enak znesek (25), zato sta razvrščena abecedno
        assertEquals("Prevoz", rezultat.get(1).getKategorija());
        assertEquals(25.0, rezultat.get(1).getDelez(), TOLERANCA);
        assertEquals("Zabava", rezultat.get(2).getKategorija());
        assertEquals(25.0, rezultat.get(2).getDelez(), TOLERANCA);

        verify(strosekRepository, times(1)).findAll();
    }

    // Pozitiven test: kategorije, ki se razlikujejo le po presledkih, se združijo v eno kategorijo
    @Test
    @DisplayName("GET /pregled/poraba združi kategorije, ki se razlikujejo samo po presledkih")
    void vrniPorabo_kategorijaSPresledki_zdruziVIstoKategorijo() {
        when(strosekRepository.findAll()).thenReturn(List.of(
                new Strosek("Kruh", 3.5, "Hrana"),
                new Strosek("Mleko", 1.5, "  Hrana  ")
        ));

        List<PorabaPoKategoriji> rezultat = pregledController.vrniPorabo();

        assertEquals(1, rezultat.size());
        assertEquals("Hrana", rezultat.get(0).getKategorija());
        assertEquals(5.0, rezultat.get(0).getSkupniZnesek(), TOLERANCA);
        assertEquals(100.0, rezultat.get(0).getDelez(), TOLERANCA);
    }

    // Negativen (robni) test: strošek brez kategorije (null, prazen niz ali samo presledki)
    // se uvrsti v posebno kategorijo "Brez kategorije". Test se izvede trikrat.
    @ParameterizedTest(name = "kategorija = \"{0}\"")
    @NullSource
    @ValueSource(strings = {"", "   "})
    @DisplayName("GET /pregled/poraba strošek brez kategorije uvrsti v 'Brez kategorije'")
    void vrniPorabo_brezKategorije_uvrstiVBrezKategorije(String neveljavnaKategorija) {
        when(strosekRepository.findAll()).thenReturn(List.of(
                new Strosek("Neznan strošek", 12.0, neveljavnaKategorija)
        ));

        List<PorabaPoKategoriji> rezultat = pregledController.vrniPorabo();

        assertEquals(1, rezultat.size());
        assertEquals("Brez kategorije", rezultat.get(0).getKategorija());
        assertEquals(12.0, rezultat.get(0).getSkupniZnesek(), TOLERANCA);
    }

    // Negativen test: če ni nobenega stroška, kontroler vrne prazen seznam in ne vrže izjeme
    @Test
    @DisplayName("GET /pregled/poraba vrne prazen seznam, če ni nobenega stroška")
    void vrniPorabo_niStroskov_vrnePrazenSeznam() {
        when(strosekRepository.findAll()).thenReturn(List.of());

        List<PorabaPoKategoriji> rezultat = assertDoesNotThrow(() -> pregledController.vrniPorabo());

        assertNotNull(rezultat);
        assertTrue(rezultat.isEmpty());
    }

    // Negativen (robni) test: če je skupna poraba 0, mora biti delež 0 in ne NaN
    // (preveri zaščito pred deljenjem z nič).
    @Test
    @DisplayName("GET /pregled/poraba pri skupni porabi 0 vrne delež 0 (brez deljenja z nič)")
    void vrniPorabo_vsiZneskiNic_delezJeNicInNeNaN() {
        when(strosekRepository.findAll()).thenReturn(List.of(
                new Strosek("Brezplačen vstop", 0.0, "Zabava"),
                new Strosek("Brezplačna vožnja", 0.0, "Prevoz")
        ));

        List<PorabaPoKategoriji> rezultat = pregledController.vrniPorabo();

        assertEquals(2, rezultat.size());
        for (PorabaPoKategoriji poraba : rezultat) {
            assertFalse(Double.isNaN(poraba.getDelez()), "Delež ne sme biti NaN");
            assertEquals(0.0, poraba.getDelez(), TOLERANCA);
        }
    }
}
