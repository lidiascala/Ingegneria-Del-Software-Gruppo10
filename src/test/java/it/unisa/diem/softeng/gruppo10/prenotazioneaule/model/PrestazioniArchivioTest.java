/**
 * @file PrestazioniArchivioTest.java
 * @brief Test di prestazioni e scalabilita sui volumi definiti da NF6 e NF7.
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

public class PrestazioniArchivioTest {

    private static final Clock OROLOGIO_FISSO =
            Clock.fixed(Instant.parse("2026-12-10T08:00:00Z"), ZoneId.of("UTC"));

    private static final int NUM_AULE = 200;
    private static final int NUM_DOCENTI = 500;

    @TempDir
    Path tempDir;

    private DatiArchivio creaDatiPopolati(int numAule, int numDocenti, int numPrenotazioni, boolean includiConflittoFuturo) {
        List<Aula> aule = new ArrayList<>(numAule);
        for (int i = 0; i < numAule; i++) {
            String codice = String.format("A%03d", i);
            aule.add(new Aula(codice, "Aula " + codice, "Edificio F" + (i % 5), i % 4, 30 + (i % 18) * 10));
        }

        List<Docente> docenti = new ArrayList<>(numDocenti);
        for (int i = 0; i < numDocenti; i++) {
            String codice = String.format("%03d", i);
            docenti.add(new Docente("docente" + codice + "@unisa.it", "Nome" + codice, "Cognome" + codice));
        }

        List<Prenotazione> prenotazioni = new ArrayList<>(numPrenotazioni);
        int prenotazioniStoriche = includiConflittoFuturo ? numPrenotazioni - 1 : numPrenotazioni;
        LocalDate dataBase = LocalDate.of(2023, 1, 9);

        for (int i = 0; i < prenotazioniStoriche; i++) {
            LocalDate data = dataBase.plusDays(i / 40);
            Aula aula = aule.get(i % numAule);
            Docente docente = docenti.get(i % numDocenti);
            prenotazioni.add(new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Corso " + i,
                    25, data, LocalTime.of(9, 0), LocalTime.of(11, 0)));
        }

        if (includiConflittoFuturo) {
            prenotazioni.add(new Prenotazione(aule.get(0), docenti.get(0), TipoAttivita.LEZIONE, "Corso Futuro",
                    25, LocalDate.of(2027, 2, 1), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        }

        return new DatiArchivio(aule, docenti, prenotazioni);
    }

    // ---------- NF6: 200 aule, 500 docenti, 5.000 prenotazioni ----------

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    public void nf6CaricamentoESalvataggioEntroCinqueSecondi() throws Exception {
        Path fileArchivio = tempDir.resolve("archivio_nf6.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(fileArchivio.toString());
        DatiArchivio dati = creaDatiPopolati(NUM_AULE, NUM_DOCENTI, 5000, false);

        assertTimeout(Duration.ofSeconds(5), () -> persistenza.salva(dati));

        Archivio archivio = new Archivio(persistenza, Configurazione.predefinita(), OROLOGIO_FISSO);
        assertTimeout(Duration.ofSeconds(5), archivio::carica);

        assertEquals(NUM_AULE, archivio.getAule().getElenco().size());
        assertEquals(NUM_DOCENTI, archivio.getDocenti().getElenco().size());
        assertEquals(5000, archivio.getPrenotazioni().getElenco().size());
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    public void nf6RicercaOrdinamentoEFiltraggioEntroDueSecondi() throws Exception {
        Path fileArchivio = tempDir.resolve("archivio_nf6_query.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(fileArchivio.toString());
        persistenza.salva(creaDatiPopolati(NUM_AULE, NUM_DOCENTI, 5000, false));

        Archivio archivio = new Archivio(persistenza, Configurazione.predefinita(), OROLOGIO_FISSO);
        archivio.carica();

        Aula aulaTarget = archivio.getAule().trova("A050");
        Docente docenteTarget = archivio.getDocenti().trova("docente050@unisa.it");

        List<Aula> elencoAule = assertTimeout(Duration.ofSeconds(2), () -> archivio.getAule().getElenco());
        assertEquals(NUM_AULE, elencoAule.size());

        List<Aula> aulePerNome = assertTimeout(Duration.ofSeconds(2), () -> archivio.getAule().cercaPerNome("A05"));
        assertFalse(aulePerNome.isEmpty());

        List<Aula> aulePerCodice = assertTimeout(Duration.ofSeconds(2), () -> archivio.getAule().cercaPerCodice("A050"));
        assertEquals(1, aulePerCodice.size());
        
        List<Aula> aulePerCodiceParziale = assertTimeout(Duration.ofSeconds(2),() -> archivio.getAule().filtraPerCodice("A05"));
        assertEquals(10, aulePerCodiceParziale.size());


        List<Aula> auleCapienti = assertTimeout(Duration.ofSeconds(2),
                () -> archivio.getAule().cercaPerCapienzaMinima(100));
        assertFalse(auleCapienti.isEmpty());

        List<Docente> elencoDocenti = assertTimeout(Duration.ofSeconds(2), () -> archivio.getDocenti().getElenco());
        assertEquals(NUM_DOCENTI, elencoDocenti.size());

        List<Docente> docentiCognome = assertTimeout(Duration.ofSeconds(2),
                () -> archivio.getDocenti().cercaPerCognome("Cognome05"));
        assertFalse(docentiCognome.isEmpty());

        List<Docente> docentiNome = assertTimeout(
        Duration.ofSeconds(2),
        () -> archivio.getDocenti().cercaPerNome("Nome05"));

        assertEquals(10, docentiNome.size());

        List<Docente> emailParziali = assertTimeout(
                Duration.ofSeconds(2),
                () -> archivio.getDocenti().cercaPerEmail("docente05"));

        assertEquals(10, emailParziali.size());

        List<Prenotazione> elencoPrenotazioni = assertTimeout(Duration.ofSeconds(2),
                () -> archivio.getPrenotazioni().getElenco());
        assertEquals(5000, elencoPrenotazioni.size());

        List<Prenotazione> filtrate = assertTimeout(Duration.ofSeconds(2),
                () -> archivio.getPrenotazioni().filtra(aulaTarget, docenteTarget));
        assertFalse(filtrate.isEmpty());
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    public void nf6DisponibilitaEAlternativeEntroDueSecondi() throws Exception {
        Path fileArchivio = tempDir.resolve("archivio_nf6_alt.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(fileArchivio.toString());
        persistenza.salva(creaDatiPopolati(NUM_AULE, NUM_DOCENTI, 5000, true));

        Archivio archivio = new Archivio(persistenza, Configurazione.predefinita(), OROLOGIO_FISSO);
        archivio.carica();

        LocalDate dataConflitto = LocalDate.of(2027, 2, 1);
        List<Aula> tutteLeAule = archivio.getAule().getElenco();

        List<Aula> disponibili = assertTimeout(Duration.ofSeconds(2), () ->
                archivio.getPrenotazioni().auleDisponibili(
                        tutteLeAule, dataConflitto, LocalTime.of(9, 0), LocalTime.of(11, 0), 30));
        assertEquals(199, disponibili.size());

        Aula aulaOccupata = archivio.getAule().trova("A000");
        Docente altroDocente = archivio.getDocenti().trova("docente001@unisa.it");
        Prenotazione richiesta = new Prenotazione(aulaOccupata, altroDocente, TipoAttivita.LEZIONE,
                "Richiesta in conflitto", 25, dataConflitto, LocalTime.of(9, 0), LocalTime.of(11, 0));

        SovrapposizioneException ex = assertThrows(SovrapposizioneException.class,
                () -> archivio.inserisciPrenotazione(richiesta));
        Conflitto conflitto = ex.getConflitti().get(0);

        List<Prenotazione> alternative = assertTimeout(Duration.ofSeconds(2),
                () -> archivio.calcolaAlternative(richiesta, conflitto, null));
        assertEquals(2, alternative.size());
    }

    // ---------- NF7: 200 aule, 500 docenti, 20.000 prenotazioni ----------

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    public void nf7CaricamentoESalvataggioEntroCinqueSecondi() throws Exception {
        Path fileArchivio = tempDir.resolve("archivio_nf7.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(fileArchivio.toString());
        DatiArchivio dati = creaDatiPopolati(NUM_AULE, NUM_DOCENTI, 20000, false);

        assertTimeout(Duration.ofSeconds(5), () -> persistenza.salva(dati));

        Archivio archivio = new Archivio(persistenza, Configurazione.predefinita(), OROLOGIO_FISSO);
        assertTimeout(Duration.ofSeconds(5), archivio::carica);

        assertEquals(20000, archivio.getPrenotazioni().getElenco().size());
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    public void nf7InserimentoPrenotazioneSingolaInclusoSalvataggioEntroCinqueSecondi() throws Exception {
        Path fileArchivio = tempDir.resolve("archivio_nf7_singola.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(fileArchivio.toString());
        persistenza.salva(creaDatiPopolati(NUM_AULE, NUM_DOCENTI, 20000, false));

        Archivio archivio = new Archivio(persistenza, Configurazione.predefinita(), OROLOGIO_FISSO);
        archivio.carica();

        Aula aula = archivio.getAule().trova("A000");
        Docente docente = archivio.getDocenti().trova("docente000@unisa.it");
        Prenotazione nuova = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Nuova Lezione",
                25, LocalDate.of(2027, 2, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertTimeout(Duration.ofSeconds(5), () -> archivio.inserisciPrenotazione(nuova));
        assertEquals(20001, archivio.getPrenotazioni().getElenco().size());
    }

    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    public void nf7InserimentoSerieDodiciOccorrenzeInclusoSalvataggioEntroCinqueSecondi() throws Exception {
        Path fileArchivio = tempDir.resolve("archivio_nf7_serie.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(fileArchivio.toString());
        persistenza.salva(creaDatiPopolati(NUM_AULE, NUM_DOCENTI, 20000, false));

        Archivio archivio = new Archivio(persistenza, Configurazione.predefinita(), OROLOGIO_FISSO);
        archivio.carica();

        Aula aula = archivio.getAule().trova("A000");
        Docente docente = archivio.getDocenti().trova("docente000@unisa.it");
        LocalDate primaData = LocalDate.of(2027, 3, 1);
        Prenotazione prima = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Serie Semestrale",
                25, primaData, LocalTime.of(9, 0), LocalTime.of(11, 0));

        List<Prenotazione> serie = archivio.getPrenotazioni().generaOccorrenze(prima, primaData.plusWeeks(11));
        assertEquals(12, serie.size());

        assertTimeout(Duration.ofSeconds(5), () -> archivio.inserisciSerie(serie));
        assertEquals(20012, archivio.getPrenotazioni().getElenco().size());
    }
}
