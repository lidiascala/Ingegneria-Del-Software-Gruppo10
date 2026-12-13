/**
 * @file ArchivioTest.java
 * @brief Test di unita per la facciata Archivio con stub di Persistenza e Clock fisso.
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ArchivioTest {

    private static final Clock OROLOGIO_FISSO =
            Clock.fixed(Instant.parse("2026-12-10T09:00:00Z"), ZoneId.of("UTC"));

    private PersistenzaStub persistenza;
    private Archivio archivio;

    private Aula aulaP1;
    private Aula aulaP2;
    private Docente docenteRossi;
    private Docente docenteBianchi;
    private LocalDate dataFutura;
    private LocalDate dataPassata;

    /**
     * @brief Stub in memoria di Persistenza per verificare salvataggi, backup e rollback.
     */
    private static class PersistenzaStub implements Persistenza {

        boolean esiste;
        DatiArchivio datiIniziali;
        Exception eccezioneInCarica;
        PersistenzaException eccezioneInSalva;
        PersistenzaException eccezioneInBackup;

        int conteggioSalvataggi;
        int conteggioBackup;
        final List<String> operazioni = new ArrayList<>();

        @Override
        public boolean esiste() {
            return esiste;
        }

        @Override
        public DatiArchivio carica() throws ArchivioDanneggiatoException, PersistenzaException {
            operazioni.add("carica");
            if (eccezioneInCarica instanceof ArchivioDanneggiatoException) {
                throw (ArchivioDanneggiatoException) eccezioneInCarica;
            }
            if (eccezioneInCarica instanceof PersistenzaException) {
                throw (PersistenzaException) eccezioneInCarica;
            }
            return datiIniziali;
        }

        @Override
        public void salva(DatiArchivio dati) throws PersistenzaException {
            operazioni.add("salva");
            if (eccezioneInSalva != null) {
                throw eccezioneInSalva;
            }
            this.esiste = true;
            this.conteggioSalvataggi++;
        }

        @Override
        public void conservaCopiaDanneggiata() throws PersistenzaException {
            operazioni.add("backup");
            if (eccezioneInBackup != null) {
                throw eccezioneInBackup;
            }
            this.conteggioBackup++;
        }
    }

    @BeforeEach
    public void setUp() {
        persistenza = new PersistenzaStub();
        archivio = new Archivio(persistenza, Configurazione.predefinita(), OROLOGIO_FISSO);

        aulaP1 = new Aula("P1", "Aula P1", "Edificio F", 0, 50);
        aulaP2 = new Aula("P2", "Aula P2", "Edificio F", 1, 60);
        docenteRossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        docenteBianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
        dataFutura = LocalDate.of(2026, 12, 15);
        dataPassata = LocalDate.of(2026, 12, 1);
    }

    private Prenotazione creaPrenotazione(Aula aula, Docente docente, LocalDate data, int inizio, int fine, int partecipanti) {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                partecipanti, data, LocalTime.of(inizio, 0), LocalTime.of(fine, 0));
    }

    private void preparaBase() throws Exception {
        archivio.inizializzaVuoto();
        archivio.inserisciAula(aulaP1);
        archivio.inserisciDocente(docenteRossi);
    }

    // ---------- Avvio e file danneggiato ----------

    @Test
    public void caricaConFileAssenteInizializzaVuoto() throws Exception {
        persistenza.esiste = false;
        archivio.carica();

        assertTrue(archivio.getAule().getElenco().isEmpty());
        assertTrue(archivio.getDocenti().getElenco().isEmpty());
        assertTrue(archivio.getPrenotazioni().getElenco().isEmpty());
        assertEquals(0, persistenza.conteggioSalvataggi);
    }

    @Test
    public void caricaConFileValidoPopolaArchivio() throws Exception {
        Prenotazione p = creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 30);
        persistenza.esiste = true;
        persistenza.datiIniziali = new DatiArchivio(
                Collections.singletonList(aulaP1),
                Collections.singletonList(docenteRossi),
                Collections.singletonList(p));

        archivio.carica();

        assertEquals(1, archivio.getAule().getElenco().size());
        assertEquals(1, archivio.getDocenti().getElenco().size());
        assertEquals(p.getId(), archivio.getPrenotazioni().getElenco().get(0).getId());
    }

    @Test
    public void caricaConFileDanneggiatoLanciaEccezione() {
        persistenza.esiste = true;
        persistenza.eccezioneInCarica = new ArchivioDanneggiatoException("File corrotto", new RuntimeException());

        assertThrows(ArchivioDanneggiatoException.class, () -> archivio.carica());
        assertEquals(0, persistenza.conteggioBackup);
        assertEquals(0, persistenza.conteggioSalvataggi);
    }

    @Test
    public void inizializzaVuotoSvuotaArchivio() throws Exception {
        preparaBase();
        archivio.inserisciPrenotazione(creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 20));

        archivio.inizializzaVuoto();

        assertTrue(archivio.getAule().getElenco().isEmpty());
        assertTrue(archivio.getDocenti().getElenco().isEmpty());
        assertTrue(archivio.getPrenotazioni().getElenco().isEmpty());
    }

    @Test
    public void proseguiDopoDannoFaBackupSoloAlPrimoSalvataggio() throws Exception {
        archivio.proseguiDopoDanno();
        assertEquals(0, persistenza.conteggioBackup);

        archivio.inserisciAula(aulaP1);
        archivio.inserisciAula(aulaP2);

        assertEquals(Arrays.asList("backup", "salva", "salva"), persistenza.operazioni);
    }

    @Test
    public void proseguiDopoDannoAnnullaModificaSeBackupFallisce() {
        archivio.proseguiDopoDanno();
        persistenza.eccezioneInBackup = new PersistenzaException("Backup fallito", null);

        assertThrows(PersistenzaException.class, () -> archivio.inserisciAula(aulaP1));
        assertEquals(0, persistenza.conteggioSalvataggi);
        assertTrue(archivio.getAule().getElenco().isEmpty());
    }

    // ---------- Aule ----------

    @Test
    public void inserisciAulaValidaSalva() throws Exception {
        archivio.inizializzaVuoto();
        archivio.inserisciAula(aulaP1);

        assertEquals("P1", archivio.getAule().trova("P1").getCodice());
        assertEquals(1, persistenza.conteggioSalvataggi);
    }

    @Test
    public void modificaAulaAggiornaCampiESalva() throws Exception {
        archivio.inizializzaVuoto();
        archivio.inserisciAula(aulaP1);

        archivio.modificaAula("P1", "Aula Magna", "Edificio E", 2, 120);

        Aula aggiornata = archivio.getAule().trova("P1");
        assertEquals("Aula Magna", aggiornata.getNome());
        assertEquals(120, aggiornata.getCapienza());
        assertEquals(2, persistenza.conteggioSalvataggi);
    }

    @Test
    public void modificaAulaRifiutaCapienzaInferioreAPrenotazioneAttiva() throws Exception {
        preparaBase();
        archivio.inserisciPrenotazione(creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 40));
        int salvataggiPrima = persistenza.conteggioSalvataggi;

        assertThrows(DatiNonValidiException.class,
                () -> archivio.modificaAula("P1", "Aula P1", "Edificio F", 0, 35));
        assertEquals(50, archivio.getAule().trova("P1").getCapienza());
        assertEquals(salvataggiPrima, persistenza.conteggioSalvataggi);
    }

    @Test
    public void eliminaAulaBloccataConPrenotazioneAttiva() throws Exception {
        preparaBase();
        archivio.inserisciPrenotazione(creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 20));

        EliminazioneNonConsentitaException ex = assertThrows(
                EliminazioneNonConsentitaException.class, () -> archivio.eliminaAula("P1"));
        assertEquals(1, ex.getNumeroPrenotazioni());
    }

    @Test
    public void eliminaAulaRimuovePrenotazioneConclusa() throws Exception {
        Prenotazione conclusa = creaPrenotazione(aulaP1, docenteRossi, dataPassata, 9, 11, 20);
        persistenza.esiste = true;
        persistenza.datiIniziali = new DatiArchivio(
                Collections.singletonList(aulaP1),
                Collections.singletonList(docenteRossi),
                Collections.singletonList(conclusa));
        archivio.carica();

        archivio.eliminaAula("P1");

        assertTrue(archivio.getAule().getElenco().isEmpty());
        assertTrue(archivio.getPrenotazioni().getElenco().isEmpty());
    }

    // ---------- Docenti ----------

    @Test
    public void inserisciDocenteValidoSalva() throws Exception {
        archivio.inizializzaVuoto();
        archivio.inserisciDocente(docenteRossi);

        assertEquals(docenteRossi.getId(), archivio.getDocenti().trova("mario.rossi@unisa.it").getId());
        assertEquals(1, persistenza.conteggioSalvataggi);
    }

    @Test
    public void modificaDocenteAggiornaDatiEMantienePrenotazione() throws Exception {
        preparaBase();
        UUID idDocente = docenteRossi.getId();
        archivio.inserisciPrenotazione(creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 20));

        archivio.modificaDocente("mario.rossi@unisa.it", "Marco", "Russo", "m.russo@unisa.it");

        Docente aggiornato = archivio.getDocenti().trova("m.russo@unisa.it");
        assertEquals(idDocente, aggiornato.getId());
        assertEquals("Russo", aggiornato.getCognome());
        Prenotazione p = archivio.getPrenotazioni().getElenco().get(0);
        assertEquals(idDocente, p.getDocente().getId());
        assertEquals("m.russo@unisa.it", p.getDocente().getEmail());
    }

    @Test
    public void eliminaDocenteBloccatoConPrenotazioneAttiva() throws Exception {
        preparaBase();
        archivio.inserisciPrenotazione(creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 20));

        EliminazioneNonConsentitaException ex = assertThrows(
                EliminazioneNonConsentitaException.class, () -> archivio.eliminaDocente("mario.rossi@unisa.it"));
        assertEquals(1, ex.getNumeroPrenotazioni());
    }

    @Test
    public void eliminaDocenteRimuovePrenotazioneConclusa() throws Exception {
        Prenotazione conclusa = creaPrenotazione(aulaP1, docenteRossi, dataPassata, 9, 11, 20);
        persistenza.esiste = true;
        persistenza.datiIniziali = new DatiArchivio(
                Collections.singletonList(aulaP1),
                Collections.singletonList(docenteRossi),
                Collections.singletonList(conclusa));
        archivio.carica();

        archivio.eliminaDocente("mario.rossi@unisa.it");

        assertTrue(archivio.getDocenti().getElenco().isEmpty());
        assertTrue(archivio.getPrenotazioni().getElenco().isEmpty());
    }

    // ---------- Prenotazioni, serie e alternative ----------

    @Test
    public void inserisciPrenotazioneValidaSalva() throws Exception {
        preparaBase();
        Prenotazione p = creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 30);

        archivio.inserisciPrenotazione(p);

        assertEquals(1, archivio.getPrenotazioni().getElenco().size());
        assertEquals(p.getId(), archivio.getPrenotazioni().getElenco().get(0).getId());
        assertEquals(3, persistenza.conteggioSalvataggi);
    }

    @Test
    public void inserisciPrenotazioneConAulaODocenteAssentiLanciaEccezione() throws Exception {
        archivio.inizializzaVuoto();
        archivio.inserisciDocente(docenteRossi);
        Prenotazione senzaAula = creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 20);
        assertThrows(ElementoNonTrovatoException.class, () -> archivio.inserisciPrenotazione(senzaAula));

        archivio.inserisciAula(aulaP1);
        Prenotazione senzaDocente = creaPrenotazione(aulaP1, docenteBianchi, dataFutura, 9, 11, 20);
        assertThrows(ElementoNonTrovatoException.class, () -> archivio.inserisciPrenotazione(senzaDocente));
        assertEquals(2, persistenza.conteggioSalvataggi);
    }

    @Test
    public void inserisciSerieSalvaUnaSolaVolta() throws Exception {
        preparaBase();
        Prenotazione prima = creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 25);
        List<Prenotazione> serie = archivio.getPrenotazioni().generaOccorrenze(prima, dataFutura.plusWeeks(2));
        int salvataggiPrima = persistenza.conteggioSalvataggi;

        archivio.inserisciSerie(serie);

        assertEquals(3, archivio.getPrenotazioni().getElenco().size());
        assertEquals(salvataggiPrima + 1, persistenza.conteggioSalvataggi);
    }

    @Test
    public void modificaPrenotazioneFuturaAggiornaESalva() throws Exception {
        preparaBase();
        Prenotazione originale = creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 25);
        archivio.inserisciPrenotazione(originale);
        Prenotazione aggiornata = originale.conNuoviOrari(
                dataFutura.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0));

        archivio.modificaPrenotazione(originale, aggiornata);

        Prenotazione salvata = archivio.getPrenotazioni().getElenco().get(0);
        assertEquals(originale.getId(), salvata.getId());
        assertEquals(LocalTime.of(14, 0), salvata.getOraInizio());
    }

    @Test
    public void cancellaPrenotazioneSingolaRimuoveESalva() throws Exception {
        preparaBase();
        Prenotazione p = creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 25);
        archivio.inserisciPrenotazione(p);
        int salvataggiPrima = persistenza.conteggioSalvataggi;

        archivio.cancellaPrenotazione(p);

        assertTrue(archivio.getPrenotazioni().getElenco().isEmpty());
        assertEquals(salvataggiPrima + 1, persistenza.conteggioSalvataggi);
    }

    @Test
    public void cancellaOccorrenzaESuccessiveRimuoveDallaSecondaInPoi() throws Exception {
        preparaBase();
        Prenotazione prima = creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 25);
        List<Prenotazione> serie = archivio.getPrenotazioni().generaOccorrenze(prima, dataFutura.plusWeeks(2));
        archivio.inserisciSerie(serie);

        List<Prenotazione> elenco = archivio.getPrenotazioni().getElenco();
        int rimosse = archivio.cancellaOccorrenzaESuccessive(elenco.get(1));

        assertEquals(2, rimosse);
        assertEquals(1, archivio.getPrenotazioni().getElenco().size());
        assertEquals(elenco.get(0).getId(), archivio.getPrenotazioni().getElenco().get(0).getId());
    }

    @Test
    public void calcolaAlternativeRestituisceProposteSenzaSalvare() throws Exception {
        preparaBase();
        archivio.inserisciAula(aulaP2);
        archivio.inserisciDocente(docenteBianchi);
        archivio.inserisciPrenotazione(creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 25));

        Prenotazione richiesta = creaPrenotazione(aulaP1, docenteBianchi, dataFutura, 9, 11, 30);
        SovrapposizioneException ex = assertThrows(
                SovrapposizioneException.class, () -> archivio.inserisciPrenotazione(richiesta));
        int salvataggiPrima = persistenza.conteggioSalvataggi;

        List<Prenotazione> proposte = archivio.calcolaAlternative(richiesta, ex.getConflitti().get(0), null);

        assertEquals(2, proposte.size());
        boolean trovataAulaAlt = false;
        boolean trovataFasciaAlt = false;
        for (Prenotazione proposta : proposte) {
            if ("P2".equals(proposta.getAula().getCodice())
                    && LocalTime.of(9, 0).equals(proposta.getOraInizio())
                    && LocalTime.of(11, 0).equals(proposta.getOraFine())) {
                trovataAulaAlt = true;
            } else if ("P1".equals(proposta.getAula().getCodice())
                    && LocalTime.of(11, 0).equals(proposta.getOraInizio())
                    && LocalTime.of(13, 0).equals(proposta.getOraFine())) {
                trovataFasciaAlt = true;
            }
        }
        assertTrue(trovataAulaAlt);
        assertTrue(trovataFasciaAlt);
        assertEquals(salvataggiPrima, persistenza.conteggioSalvataggi);
    }

    // ---------- Rollback su errore di salvataggio (FI26.4) ----------

    @Test
    public void rollbackInserimentoSeSalvataggioFallisce() {
        archivio.inizializzaVuoto();
        persistenza.eccezioneInSalva = new PersistenzaException("Errore salvataggio", null);

        assertThrows(PersistenzaException.class, () -> archivio.inserisciAula(aulaP1));
        assertTrue(archivio.getAule().getElenco().isEmpty());
    }

    @Test
    public void rollbackModificaSeSalvataggioFallisce() throws Exception {
        archivio.inizializzaVuoto();
        archivio.inserisciAula(aulaP1);
        persistenza.eccezioneInSalva = new PersistenzaException("Errore salvataggio", null);

        assertThrows(PersistenzaException.class,
                () -> archivio.modificaAula("P1", "Altro Nome", "Edificio E", 3, 90));

        Aula ripristinata = archivio.getAule().trova("P1");
        assertEquals("Aula P1", ripristinata.getNome());
        assertEquals(50, ripristinata.getCapienza());
    }

    @Test
    public void rollbackEliminazioneSeSalvataggioFallisce() throws Exception {
        Prenotazione conclusa = creaPrenotazione(aulaP1, docenteRossi, dataPassata, 9, 11, 20);
        persistenza.esiste = true;
        persistenza.datiIniziali = new DatiArchivio(
                Collections.singletonList(aulaP1),
                Collections.singletonList(docenteRossi),
                Collections.singletonList(conclusa));
        archivio.carica();
        persistenza.eccezioneInSalva = new PersistenzaException("Errore salvataggio", null);

        assertThrows(PersistenzaException.class, () -> archivio.eliminaAula("P1"));

        assertEquals(1, archivio.getAule().getElenco().size());
        assertEquals(1, archivio.getPrenotazioni().getElenco().size());
        assertEquals(conclusa.getId(), archivio.getPrenotazioni().getElenco().get(0).getId());
    }

    @Test
    public void modificaPrenotazionePreservaIdESerieDaNuovaIstanza() throws Exception {
        preparaBase();
        archivio.inserisciDocente(docenteBianchi);
        LocalDate termine = dataFutura.plusWeeks(1);
        Prenotazione prima = creaPrenotazione(aulaP1, docenteRossi, dataFutura, 9, 11, 25);
        archivio.inserisciSerie(archivio.getPrenotazioni().generaOccorrenze(prima, termine));

        Prenotazione originale = archivio.getPrenotazioni().getElenco().get(0);
        Prenotazione nuovaIstanza = new Prenotazione(
                aulaP1, docenteBianchi, TipoAttivita.ESAME, "Esame Finale", 35,
                dataFutura.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0));

        archivio.modificaPrenotazione(originale, nuovaIstanza);

        Prenotazione salvata = archivio.getPrenotazioni().getElenco().get(0);
        assertEquals(originale.getId(), salvata.getId());
        assertEquals(originale.getIdSerie(), salvata.getIdSerie());
        assertEquals(termine, salvata.getDataTermineSerie());
        assertEquals(docenteBianchi.getId(), salvata.getDocente().getId());
        assertEquals("Esame Finale", salvata.getDenominazione());
        assertEquals(35, salvata.getPartecipanti());
    }

    /**
     * @brief Verifica che la capienza utilizzata sia quella
     *        dell'aula registrata in archivio (FI24).
     */
    @Test
    public void inserimentoRifiutaPartecipantiOltreLaCapienzaRegistrata()
            throws Exception {

        preparaBase();

        Aula copia = new Aula(
                "P1", "Aula P1", "Edificio F", 0, 100);

        Prenotazione richiesta = creaPrenotazione(
                copia, docenteRossi, dataFutura, 9, 11, 51);

        int salvataggi = persistenza.conteggioSalvataggi;

        DatiNonValidiException errore = assertThrows(
                DatiNonValidiException.class,
                () -> archivio.inserisciPrenotazione(richiesta));

        assertEquals("partecipanti", errore.getCampo());
        assertTrue(archivio.getPrenotazioni().getElenco().isEmpty());
        assertEquals(salvataggi, persistenza.conteggioSalvataggi);
    }
}
