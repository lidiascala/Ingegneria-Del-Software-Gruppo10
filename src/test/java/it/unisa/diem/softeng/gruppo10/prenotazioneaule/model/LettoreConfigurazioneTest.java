package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.Arrays;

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
 * @brief Verifica il caricamento della configurazione esterna secondo FI27 ed ED5.
 *
 * Controlla la lettura dei parametri validi, l'applicazione dei valori
 * predefiniti e la gestione degli avvisi relativi all'ultima lettura.
 * Ogni test usa una directory temporanea dedicata.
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
    public void leggiCaricaOrariEDominiConfiguratiSenzaAvvisi()
            throws IOException {
        Path file = scriviConfigurazione(
                "orarioMinimo=09:15",
                "orarioMassimo=18:45",
                "dominiAmmessi=@campus.it,@docenti.it"
        );

        Configurazione configurazione = lettore.leggi(file.toString());

        assertAll(
                () -> assertEquals(LocalTime.of(9, 15), configurazione.getOrarioMinimo()),
                () -> assertEquals(LocalTime.of(18, 45), configurazione.getOrarioMassimo()),
                () -> assertEquals(2, configurazione.getDominiAmmessi().size()),
                () -> assertTrue(configurazione.isDominioAmmesso("mario@campus.it")),
                () -> assertTrue(configurazione.isDominioAmmesso("anna@docenti.it")),
                () -> assertFalse(configurazione.isDominioAmmesso("mario@unisa.it")),
                () -> assertTrue(lettore.getAvvisi().isEmpty())
        );
    }

    @Test
    public void leggiFileAssenteUsaIPredefinitiESegnalaUnAvviso() {
        Path fileAssente = directoryTemporanea.resolve("assente.properties");

        Configurazione configurazione = lettore.leggi(fileAssente.toString());

        verificaConfigurazionePredefinita(configurazione);
        assertFalse(lettore.getAvvisi().isEmpty());
    }

    @Test
    public void leggiFileVuotoUsaIPredefinitiESegnalaUnAvviso()
            throws IOException {
        Path file = scriviConfigurazione();

        Configurazione configurazione = lettore.leggi(file.toString());

        verificaConfigurazionePredefinita(configurazione);
        assertFalse(lettore.getAvvisi().isEmpty());
    }

    @Test
    public void leggiSenzaOrariUsaLaFasciaPredefinitaEConservaIlDominio()
            throws IOException {
        Path file = scriviConfigurazione("dominiAmmessi=@campus.it");

        Configurazione configurazione = lettore.leggi(file.toString());

        assertAll(
                () -> assertEquals(LocalTime.of(8, 0), configurazione.getOrarioMinimo()),
                () -> assertEquals(LocalTime.of(20, 0), configurazione.getOrarioMassimo()),
                () -> assertTrue(configurazione.isDominioAmmesso("mario@campus.it")),
                () -> assertFalse(configurazione.isDominioAmmesso("mario@unisa.it")),
                () -> assertFalse(lettore.getAvvisi().isEmpty())
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"09:00", "08:59", "25:00", "abc"})
    public void leggiConOrarioMassimoNonValidoRipristinaSoloLaFascia(
            String orarioMassimo) throws IOException {
        Path file = scriviConfigurazione(
                "orarioMinimo=09:00",
                "orarioMassimo=" + orarioMassimo,
                "dominiAmmessi=@campus.it"
        );

        Configurazione configurazione = lettore.leggi(file.toString());

        assertAll(
                () -> assertEquals(LocalTime.of(8, 0), configurazione.getOrarioMinimo()),
                () -> assertEquals(LocalTime.of(20, 0), configurazione.getOrarioMassimo()),
                () -> assertTrue(configurazione.isDominioAmmesso("mario@campus.it")),
                () -> assertFalse(configurazione.isDominioAmmesso("mario@unisa.it")),
                () -> assertFalse(lettore.getAvvisi().isEmpty())
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "dominiAmmessi="})
    public void leggiConDominiAssentiOVuotiRipristinaSoloIlDominio(
            String rigaDomini) throws IOException {
        // Una riga vuota lascia assente la proprietà. "dominiAmmessi=" la dichiara vuota.
        Path file = scriviConfigurazione(
                "orarioMinimo=10:00",
                "orarioMassimo=16:30",
                rigaDomini
        );

        Configurazione configurazione = lettore.leggi(file.toString());

        assertAll(
                () -> assertEquals(LocalTime.of(10, 0), configurazione.getOrarioMinimo()),
                () -> assertEquals(LocalTime.of(16, 30), configurazione.getOrarioMassimo()),
                () -> assertEquals(1, configurazione.getDominiAmmessi().size()),
                () -> assertTrue(configurazione.isDominioAmmesso("mario@unisa.it")),
                () -> assertFalse(lettore.getAvvisi().isEmpty())
        );
    }

    @Test
    public void secondaLetturaValidaAzzeraGliAvvisiDellaPrima()
            throws IOException {
        Path file = directoryTemporanea.resolve("config.properties");
        lettore.leggi(file.toString());
        assertFalse(lettore.getAvvisi().isEmpty(), "La prima lettura deve segnalare il file assente");

        scriviConfigurazione(
                "orarioMinimo=09:00",
                "orarioMassimo=17:00",
                "dominiAmmessi=@campus.it"
        );
        Configurazione configurazione = lettore.leggi(file.toString());

        assertAll(
                () -> assertEquals(LocalTime.of(9, 0), configurazione.getOrarioMinimo()),
                () -> assertTrue(configurazione.isDominioAmmesso("mario@campus.it")),
                () -> assertTrue(lettore.getAvvisi().isEmpty(),
                        "Dopo una lettura valida gli avvisi precedenti devono essere eliminati")
        );
    }

    private Path scriviConfigurazione(String... righe) throws IOException {
        Path file = directoryTemporanea.resolve("config.properties");
        Files.write(file, Arrays.asList(righe), StandardCharsets.UTF_8);
        return file;
    }

    private void verificaConfigurazionePredefinita(Configurazione configurazione) {
        assertAll(
                () -> assertEquals(LocalTime.of(8, 0), configurazione.getOrarioMinimo()),
                () -> assertEquals(LocalTime.of(20, 0), configurazione.getOrarioMassimo()),
                () -> assertEquals(1, configurazione.getDominiAmmessi().size()),
                () -> assertTrue(configurazione.isDominioAmmesso("mario@unisa.it"))
        );
    }
}