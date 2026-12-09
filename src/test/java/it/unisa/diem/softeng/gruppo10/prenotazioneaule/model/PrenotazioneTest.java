/**
 * @file PrenotazioneTest.java
 * @brief Test di unita per la classe Prenotazione.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PrenotazioneTest {

    private Aula aula;
    private Docente docente;
    private LocalDate giorno;
    private Prenotazione prenotazione;

    @BeforeEach
    public void setUp() {
        aula = new Aula("P1", "Aula P1", "Edificio F", 0, 50);
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        giorno = LocalDate.of(2026, 12, 15);
        prenotazione = prenota(giorno, 9, 11);
    }

    /**
     * @brief Crea una prenotazione di lezione nell'aula e con il docente di test.
     */
    private Prenotazione prenota(LocalDate data, int oraInizio, int oraFine) {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi", 30,
                data, LocalTime.of(oraInizio, 0), LocalTime.of(oraFine, 0));
    }

    // ---------- Costruttori e getter ----------

    @Test
    public void costruttoreInizializzaTuttiICampi() {
        assertSame(aula, prenotazione.getAula());
        assertSame(docente, prenotazione.getDocente());
        assertEquals(TipoAttivita.LEZIONE, prenotazione.getTipo());
        assertEquals("Analisi", prenotazione.getDenominazione());
        assertEquals(30, prenotazione.getPartecipanti());
        assertEquals(giorno, prenotazione.getData());
        assertEquals(LocalTime.of(9, 0), prenotazione.getOraInizio());
        assertEquals(LocalTime.of(11, 0), prenotazione.getOraFine());
    }

    @Test
    public void costruttorePubblicoGeneraUnIdNonNullo() {
        assertNotNull(prenotazione.getId());
    }

    @Test
    public void dueNuovePrenotazioniHannoIdDiversi() {
        Prenotazione altra = prenota(giorno, 9, 11);
        assertNotEquals(prenotazione.getId(), altra.getId());
    }

    @Test
    public void nuovaPrenotazioneNasceSingola() {
        assertNull(prenotazione.getIdSerie());
        assertNull(prenotazione.getDataTermineSerie());
        assertFalse(prenotazione.isOccorrenza());
    }

    @Test
    public void costruttoreConIdConservaLIdENasceSingola() {
        UUID id = UUID.randomUUID();
        Prenotazione ricostruita = new Prenotazione(id, aula, docente, TipoAttivita.ESAME,
                "Esame Analisi", 40, giorno, LocalTime.of(14, 0), LocalTime.of(16, 0));
        assertEquals(id, ricostruita.getId());
        assertEquals(TipoAttivita.ESAME, ricostruita.getTipo());
        assertFalse(ricostruita.isOccorrenza());
    }

    @Test
    public void getInizioEGetFineCombinanoDataEOra() {
        assertEquals(LocalDateTime.of(2026, 12, 15, 9, 0), prenotazione.getInizio());
        assertEquals(LocalDateTime.of(2026, 12, 15, 11, 0), prenotazione.getFine());
    }

    // ---------- Serie (ED3.7) ----------

    @Test
    public void setSerieRendeLaPrenotazioneUnOccorrenza() {
        LocalDate termine = LocalDate.of(2027, 1, 12);
        prenotazione.setSerie("S-1", termine);
        assertTrue(prenotazione.isOccorrenza());
        assertEquals("S-1", prenotazione.getIdSerie());
        assertEquals(termine, prenotazione.getDataTermineSerie());
    }

    // ---------- isIniziata e isConclusa (FI3, FI8, FI17, FI18) ----------

    @Test
    public void primaDellInizioNonEIniziataNeConclusa() {
        LocalDateTime adesso = LocalDateTime.of(2026, 12, 15, 8, 59);
        assertFalse(prenotazione.isIniziata(adesso));
        assertFalse(prenotazione.isConclusa(adesso));
    }

    @Test
    public void esattamenteAllInizioEIniziata() {
        LocalDateTime adesso = LocalDateTime.of(2026, 12, 15, 9, 0);
        assertTrue(prenotazione.isIniziata(adesso));
        assertFalse(prenotazione.isConclusa(adesso));
    }

    @Test
    public void duranteLaPrenotazioneEInCorso() {
        LocalDateTime adesso = LocalDateTime.of(2026, 12, 15, 10, 0);
        assertTrue(prenotazione.isIniziata(adesso));
        assertFalse(prenotazione.isConclusa(adesso));
    }

    @Test
    public void esattamenteAllaFineEConclusa() {
        LocalDateTime adesso = LocalDateTime.of(2026, 12, 15, 11, 0);
        assertTrue(prenotazione.isIniziata(adesso));
        assertTrue(prenotazione.isConclusa(adesso));
    }

    @Test
    public void giorniDopoEConclusa() {
        LocalDateTime adesso = LocalDateTime.of(2026, 12, 20, 8, 0);
        assertTrue(prenotazione.isConclusa(adesso));
    }

    // ---------- siSovrapponeA (FI20, FI21) ----------

    /**
     * @brief Due prenotazioni consecutive non si sovrappongono (`FI20`).
     */
    @Test
    public void prenotazioniConsecutiveNonSiSovrappongono() {
        Prenotazione dopo = prenota(giorno, 11, 13);
        assertFalse(prenotazione.siSovrapponeA(dopo));
        assertFalse(dopo.siSovrapponeA(prenotazione));
    }

    @Test
    public void prenotazioniParzialmenteSovrappostesiSovrappongono() {
        Prenotazione altra = prenota(giorno, 10, 12);
        assertTrue(prenotazione.siSovrapponeA(altra));
        assertTrue(altra.siSovrapponeA(prenotazione));
    }

    @Test
    public void prenotazioneContenutaInUnAltraSiSovrappone() {
        Prenotazione lunga = prenota(giorno, 8, 13);
        assertTrue(prenotazione.siSovrapponeA(lunga));
        assertTrue(lunga.siSovrapponeA(prenotazione));
    }

    @Test
    public void prenotazioniIdentiche() {
        Prenotazione identica = prenota(giorno, 9, 11);
        assertTrue(prenotazione.siSovrapponeA(identica));
    }

    @Test
    public void prenotazioniSeparateNonSiSovrappongono() {
        Prenotazione pomeriggio = prenota(giorno, 14, 16);
        assertFalse(prenotazione.siSovrapponeA(pomeriggio));
        assertFalse(pomeriggio.siSovrapponeA(prenotazione));
    }

    @Test
    public void stessiOrariInDateDiverseNonSiSovrappongono() {
        Prenotazione giornoDopo = prenota(giorno.plusDays(1), 9, 11);
        assertFalse(prenotazione.siSovrapponeA(giornoDopo));
    }

        /**
     * @brief Verifica che `siSovrapponeA` consideri solo data e orari, non l'aula.
     *
     * Due prenotazioni nella stessa fascia ma in aule diverse si sovrappongono nel tempo:
     * stabilire se c'e un conflitto (stessa aula, `FI20`, o stesso docente, `FI21`)
     * e compito di `GestorePrenotazioni`, non dell'entita.
     */
    @Test
    public void sovrapposizioneTemporaleIndipendenteDallAula() {
        Prenotazione altraAula = prenotazione.conAula(new Aula("P2", "Aula P2", "Edificio F", 1, 60));
        assertTrue(prenotazione.siSovrapponeA(altraAula));
        assertTrue(altraAula.siSovrapponeA(prenotazione));
    }
    // ---------- conNuoviOrari (FI19.2) e conAula (FI19.1) ----------

    @Test
    public void conNuoviOrariCambiaSoloDataEOrari() {
        LocalDate nuovoGiorno = giorno.plusDays(2);
        Prenotazione copia = prenotazione.conNuoviOrari(nuovoGiorno,
                LocalTime.of(14, 0), LocalTime.of(16, 0));

        assertEquals(nuovoGiorno, copia.getData());
        assertEquals(LocalTime.of(14, 0), copia.getOraInizio());
        assertEquals(LocalTime.of(16, 0), copia.getOraFine());
        assertEquals(prenotazione.getId(), copia.getId());
        assertSame(aula, copia.getAula());
        assertSame(docente, copia.getDocente());
        assertEquals(prenotazione.getTipo(), copia.getTipo());
        assertEquals(prenotazione.getDenominazione(), copia.getDenominazione());
        assertEquals(prenotazione.getPartecipanti(), copia.getPartecipanti());
    }

    @Test
    public void conNuoviOrariNonModificaLOriginale() {
        Prenotazione copia = prenotazione.conNuoviOrari(giorno.plusDays(2),
                LocalTime.of(14, 0), LocalTime.of(16, 0));

        assertNotSame(prenotazione, copia);
        assertEquals(giorno, prenotazione.getData());
        assertEquals(LocalTime.of(9, 0), prenotazione.getOraInizio());
        assertEquals(LocalTime.of(11, 0), prenotazione.getOraFine());
    }

    @Test
    public void conNuoviOrariConservaLaSerie() {
        LocalDate termine = LocalDate.of(2027, 1, 12);
        prenotazione.setSerie("S-1", termine);
        Prenotazione copia = prenotazione.conNuoviOrari(giorno,
                LocalTime.of(14, 0), LocalTime.of(16, 0));

        assertTrue(copia.isOccorrenza());
        assertEquals("S-1", copia.getIdSerie());
        assertEquals(termine, copia.getDataTermineSerie());
    }

    @Test
    public void conAulaCambiaSoloLAula() {
        Aula altraAula = new Aula("P2", "Aula P2", "Edificio F", 1, 60);
        Prenotazione copia = prenotazione.conAula(altraAula);

        assertSame(altraAula, copia.getAula());
        assertEquals(prenotazione.getId(), copia.getId());
        assertSame(docente, copia.getDocente());
        assertEquals(prenotazione.getData(), copia.getData());
        assertEquals(prenotazione.getOraInizio(), copia.getOraInizio());
        assertEquals(prenotazione.getOraFine(), copia.getOraFine());
    }

    @Test
    public void conAulaNonModificaLOriginale() {
        Prenotazione copia = prenotazione.conAula(new Aula("P2", "Aula P2", "Edificio F", 1, 60));
        assertNotSame(prenotazione, copia);
        assertSame(aula, prenotazione.getAula());
    }

        @Test
    public void conAulaConservaLaSerie() {
        LocalDate termine = LocalDate.of(2027, 1, 12);
        prenotazione.setSerie("S-1", termine);
        Prenotazione copia = prenotazione.conAula(new Aula("P2", "Aula P2", "Edificio F", 1, 60));

        assertTrue(copia.isOccorrenza());
        assertEquals(prenotazione.getIdSerie(), copia.getIdSerie());
        assertEquals(prenotazione.getDataTermineSerie(), copia.getDataTermineSerie());
    }

    // ---------- compareTo (FI14) ----------

    @Test
    public void compareToOrdinaPerData() {
        Prenotazione giornoPrima = prenota(giorno.minusDays(1), 14, 16);
        assertTrue(giornoPrima.compareTo(prenotazione) < 0);
        assertTrue(prenotazione.compareTo(giornoPrima) > 0);
    }

    @Test
    public void compareToAParitaDiDataOrdinaPerOraDiInizio() {
        Prenotazione piuTardi = prenota(giorno, 10, 11);
        assertTrue(prenotazione.compareTo(piuTardi) < 0);
        assertTrue(piuTardi.compareTo(prenotazione) > 0);
    }

    /**
     * @brief A parita di data e ora di inizio decide il codice dell'aula (`FI14`, `FI4`).
     */
    @Test
    public void compareToAParitaDiDataEInizioOrdinaPerCodiceAula() {
        Aula aulaA = new Aula("a1", "Aula A1", "Edificio F", 0, 50);
        Prenotazione inA1 = prenotazione.conAula(aulaA);
        assertTrue(inA1.compareTo(prenotazione) < 0);
        assertTrue(prenotazione.compareTo(inA1) > 0);
    }

    @Test
    public void compareToStessaDataInizioEAulaRestituisceZero() {
        Prenotazione stessaFascia = prenota(giorno, 9, 12);
        assertEquals(0, prenotazione.compareTo(stessaFascia));
        assertEquals(0, stessaFascia.compareTo(prenotazione));
    }

    @Test
    public void ordinamentoElencoCronologico() {
        Prenotazione domani = prenota(giorno.plusDays(1), 8, 10);
        Prenotazione pomeriggio = prenota(giorno, 14, 16);
        Prenotazione inA1 = prenotazione.conAula(new Aula("A1", "Aula A1", "Edificio F", 0, 50));
        List<Prenotazione> elenco = new ArrayList<>();
        elenco.add(domani);
        elenco.add(pomeriggio);
        elenco.add(prenotazione);
        elenco.add(inA1);

        Collections.sort(elenco);

        assertSame(inA1, elenco.get(0));
        assertSame(prenotazione, elenco.get(1));
        assertSame(pomeriggio, elenco.get(2));
        assertSame(domani, elenco.get(3));
    }

    // ---------- Serializzazione (ED4) ----------

    /**
     * @brief Verifica che una prenotazione serializzata e riletta mantenga dati, id e serie.
     *
     * Insieme alla prenotazione vengono serializzate anche l'aula e il docente a cui fa
     * riferimento, che devono quindi essere a loro volta serializzabili (`ED4`).
     */
    @Test
    public void prenotazioneSerializzataERilettaMantieneIDati() throws Exception {
        prenotazione.setSerie("S-1", LocalDate.of(2027, 1, 12));

        // Scrive la prenotazione in un buffer di byte, come farebbe PersistenzaSuFile su file.
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(prenotazione);
        }
        // Rilegge la prenotazione dallo stesso buffer.
        Prenotazione riletta;
        try (ObjectInputStream in = new ObjectInputStream(
                new ByteArrayInputStream(buffer.toByteArray()))) {
            riletta = (Prenotazione) in.readObject();
        }
        // Tutti i dati letti devono coincidere con quelli originali.
        assertEquals(prenotazione.getId(), riletta.getId());
        assertEquals(prenotazione.getAula().getCodice(), riletta.getAula().getCodice());
        assertEquals(prenotazione.getDocente().getId(), riletta.getDocente().getId());
        assertEquals(prenotazione.getTipo(), riletta.getTipo());
        assertEquals(prenotazione.getDenominazione(), riletta.getDenominazione());
        assertEquals(prenotazione.getPartecipanti(), riletta.getPartecipanti());
        assertEquals(prenotazione.getData(), riletta.getData());
        assertEquals(prenotazione.getOraInizio(), riletta.getOraInizio());
        assertEquals(prenotazione.getOraFine(), riletta.getOraFine());
        assertEquals(prenotazione.getIdSerie(), riletta.getIdSerie());
        assertEquals(prenotazione.getDataTermineSerie(), riletta.getDataTermineSerie());
    }
}