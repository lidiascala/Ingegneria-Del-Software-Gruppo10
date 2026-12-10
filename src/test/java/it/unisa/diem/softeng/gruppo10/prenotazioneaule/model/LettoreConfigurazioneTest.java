package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @brief Verifica il caricamento dei parametri esterni e degli avvisi (FI27, ED5).
 *
 * Ogni test usa una directory temporanea dedicata. I valori personalizzati
 * differiscono dai predefiniti per rendere osservabile la lettura del file.
 *
 * @author Emanuele Picariello
 */
public class LettoreConfigurazioneTest {

    @TempDir
    Path directoryTemporanea;

    private LettoreConfigurazione lettore;

    @BeforeEach
    public void preparaLettore() {
        lettore = new LettoreConfigurazione();
    }

    @Test
    public void leggiCaricaOrariEDominiConfiguratiSenzaAvvisi() throws IOException {
        Path file = scriviConfigurazione(
                "orario.minimo=09:15",
                "orario.massimo=18:45",
                "domini.ammessi=@CAMPUS.IT,  @Docenti.IT");

        Configurazione configurazione = lettore.leggi(file.toString());

        assertAll(
                () -> assertEquals(LocalTime.of(9, 15), configurazione.getOrarioMinimo()),
                () -> assertEquals(LocalTime.of(18, 45), configurazione.getOrarioMassimo()),
                () -> assertEquals(new HashSet<>(Arrays.asList("campus.it", "docenti.it")),
                        configurazione.getDominiAmmessi()),
                () -> assertTrue(configurazione.isDominioAmmesso("mario@CAMPUS.IT")),
                () -> assertTrue(configurazione.isDominioAmmesso("anna@docenti.it")),
                () -> assertFalse(configurazione.isDominioAmmesso("mario@unisa.it")),
                () -> assertTrue(lettore.getAvvisi().isEmpty()));
    }

    @Test
    public void leggiFileAssenteUsaIPredefinitiESegnalaUnAvviso() {
        Path file = directoryTemporanea.resolve("assente.properties");

        Configurazione configurazione = lettore.leggi(file.toString());

        verificaConfigurazionePredefinita(configurazione);
        assertFalse(lettore.getAvvisi().isEmpty());
    }

    @Test
    public void leggiFileVuotoUsaIPredefinitiESegnalaUnAvviso() throws IOException {
        Path file = scriviConfigurazione();

        Configurazione configurazione = lettore.leggi(file.toString());

        verificaConfigurazionePredefinita(configurazione);
        assertFalse(lettore.getAvvisi().isEmpty());
    }

    @Test
    public void leggiSenzaOrariUsaLaFasciaPredefinitaEConservaIlDominio()
            throws IOException {
        Path file = scriviConfigurazione("domini.ammessi=@campus.it");

        Configurazione configurazione = lettore.leggi(file.toString());

        verificaFasciaPredefinita(configurazione);
        assertTrue(configurazione.isDominioAmmesso("mario@campus.it"));
        assertFalse(configurazione.isDominioAmmesso("mario@unisa.it"));
        assertFalse(lettore.getAvvisi().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"09:00", "08:59"})
    public void estremiUgualiOInvertitiRipristinanoLaFascia(String massimo)
            throws IOException {
        Path file = scriviConfigurazione(
                "orario.minimo=09:00",
                "orario.massimo=" + massimo,
                "domini.ammessi=@campus.it");

        Configurazione configurazione = lettore.leggi(file.toString());

        verificaFasciaPredefinita(configurazione);
        assertTrue(configurazione.isDominioAmmesso("mario@campus.it"));
        assertFalse(lettore.getAvvisi().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"25:00", "abc"})
    public void massimoIlleggibileUsaIlMassimoPredefinito(String massimo)
            throws IOException {
        Path file = scriviConfigurazione(
                "orario.minimo=08:00",
                "orario.massimo=" + massimo,
                "domini.ammessi=@campus.it");

        Configurazione configurazione = lettore.leggi(file.toString());

        verificaFasciaPredefinita(configurazione);
        assertTrue(configurazione.isDominioAmmesso("mario@campus.it"));
        assertFalse(lettore.getAvvisi().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "domini.ammessi=", "domini.ammessi=@"})
    public void leggiConDominiAssentiONonValidiRipristinaSoloIlDominio(String rigaDomini)
            throws IOException {
        Path file = scriviConfigurazione(
                "orario.minimo=10:00",
                "orario.massimo=16:30",
                rigaDomini);

        Configurazione configurazione = lettore.leggi(file.toString());

        assertAll(
                () -> assertEquals(LocalTime.of(10, 0), configurazione.getOrarioMinimo()),
                () -> assertEquals(LocalTime.of(16, 30), configurazione.getOrarioMassimo()),
                () -> assertEquals(Collections.singleton("unisa.it"), configurazione.getDominiAmmessi()),
                () -> assertTrue(configurazione.isDominioAmmesso("mario@unisa.it")),
                () -> assertFalse(lettore.getAvvisi().isEmpty()));
    }

    @Test
    public void secondaLetturaValidaAzzeraGliAvvisiDellaPrima() throws IOException {
        Path file = directoryTemporanea.resolve("config.properties");
        lettore.leggi(file.toString());
        assertFalse(lettore.getAvvisi().isEmpty());

        scriviConfigurazione(
                "orario.minimo=09:00",
                "orario.massimo=17:00",
                "domini.ammessi=@campus.it");
        Configurazione configurazione = lettore.leggi(file.toString());

        assertEquals(LocalTime.of(9, 0), configurazione.getOrarioMinimo());
        assertTrue(configurazione.isDominioAmmesso("mario@campus.it"));
        assertTrue(lettore.getAvvisi().isEmpty());
    }

    private Path scriviConfigurazione(String... righe) throws IOException {
        Path file = directoryTemporanea.resolve("config.properties");
        return Files.write(file, Arrays.asList(righe), StandardCharsets.UTF_8);
    }

    private void verificaFasciaPredefinita(Configurazione configurazione) {
        assertEquals(LocalTime.of(8, 0), configurazione.getOrarioMinimo());
        assertEquals(LocalTime.of(20, 0), configurazione.getOrarioMassimo());
    }

    private void verificaConfigurazionePredefinita(Configurazione configurazione) {
        verificaFasciaPredefinita(configurazione);
        assertEquals(Collections.singleton("unisa.it"), configurazione.getDominiAmmessi());
        assertTrue(configurazione.isDominioAmmesso("mario@unisa.it"));
    }
}