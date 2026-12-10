package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @brief Verifica prenotazioni singole e ricorrenti, conflitti, disponibilità,
 * consultazione e operazioni sulle prenotazioni concluse.
 *
 * Un orologio fisso permette di verificare i confini temporali in modo ripetibile.
 * @author Emanuele Picariello
 */
public class GestorePrenotazioniTest {

    private static final LocalDate OGGI = LocalDate.of(2026, 12, 9);
    private static final LocalDate DOMANI = OGGI.plusDays(1);

    private GestorePrenotazioni gestore;
    private Aula aulaA;
    private Aula aulaB;
    private Docente anna;
    private Docente luca;

    @BeforeEach
    public void preparaGestore() {
        Clock orologio = Clock.fixed(
                OGGI.atTime(10, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        gestore = new GestorePrenotazioni(Configurazione.predefinita(), orologio);
        aulaA = new Aula("A101", "Alfa", "F2", 0, 30);
        aulaB = new Aula("B202", "Beta", "F2", 1, 50);
        anna = new Docente("anna@unisa.it", "Anna", "Rossi");
        luca = new Docente("luca@unisa.it", "Luca", "Verdi");
    }

    @Test
    public void nuovoGestoreUsaOrologioIniettatoEParteVuoto() {
        assertEquals(OGGI.atTime(10, 0), gestore.adesso());
        assertTrue(gestore.getElenco().isEmpty());
    }

    @Test
    public void inserisceAlMomentoCorrenteAncheACapienzaPiena() throws Exception {
        Prenotazione p = crea(aulaA, anna, OGGI, 10, 11, 30);

        gestore.inserisci(p);

        assertEquals(Collections.singletonList(p), gestore.getElenco());
    }

    @Test
    public void rifiutaInizioNelPassatoAncheSeFineFutura() {
        verificaInserimentoNonValido("oraInizio", crea(aulaA, anna, OGGI, 9, 11, 20));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 31})
    public void rifiutaNumeroPartecipantiFuoriLimite(int partecipanti) {
        verificaInserimentoNonValido("partecipanti",
                crea(aulaA, anna, DOMANI, 10, 11, partecipanti));
    }

    @ParameterizedTest
    @ValueSource(ints = {9, 10})
    public void rifiutaFinePrecedenteOUgualeAllInizio(int fine) {
        verificaInserimentoNonValido("oraFine", crea(aulaA, anna, DOMANI, 10, fine, 20));
    }

    @Test
    public void rispettaLaFasciaOrariaConfigurata() throws Exception {
        Configurazione ridotta = new Configurazione(
                LocalTime.of(9, 0), LocalTime.of(17, 0),
                Collections.singleton("unisa.it"));
        gestore = new GestorePrenotazioni(ridotta,
                Clock.fixed(OGGI.atStartOfDay().toInstant(ZoneOffset.UTC),
                        ZoneOffset.UTC));

        verificaInserimentoNonValido("oraInizio", crea(aulaA, anna, DOMANI, 8, 10, 20));
        verificaInserimentoNonValido("oraFine", crea(aulaA, anna, DOMANI, 16, 18, 20));

        gestore.inserisci(crea(aulaA, anna, DOMANI, 9, 17, 20));

        assertEquals(1, gestore.getElenco().size());
    }

    @Test
    public void accettaIntervalliAdiacentiConStessaAulaEDocente() throws Exception {
        Prenotazione prima = crea(aulaA, anna, DOMANI, 10, 11, 20);
        Prenotazione seconda = crea(aulaA, anna, DOMANI, 11, 12, 20);

        gestore.inserisci(prima);
        gestore.inserisci(seconda);

        assertEquals(Arrays.asList(prima, seconda), gestore.getElenco());
    }

    @Test
    public void segnalaConflittoDiAula() throws Exception {
        verificaConflitto(aulaA, luca, CausaConflitto.AULA_OCCUPATA);
    }

    @Test
    public void segnalaConflittoDiDocente() throws Exception {
        verificaConflitto(aulaB, anna, CausaConflitto.DOCENTE_IMPEGNATO);
    }

    @Test
    public void segnalaConflittoDiAulaEDocente() throws Exception {
        verificaConflitto(aulaA, anna, CausaConflitto.ENTRAMBI);
    }

    @Test
    public void generaOccorrenzeSettimanaliConIdDistintiETermineIncluso()
            throws Exception {
        Prenotazione prima = crea(aulaA, anna, DOMANI, 10, 11, 20);
        LocalDate termine = DOMANI.plusWeeks(2);

        List<Prenotazione> serie = gestore.generaOccorrenze(prima, termine);

        assertEquals(3, serie.size());
        String idSerie = serie.get(0).getIdSerie();
        assertNotNull(idSerie);

        Set<UUID> identificatori = new HashSet<>();
        for (int i = 0; i < serie.size(); i++) {
            Prenotazione p = serie.get(i);
            assertEquals(DOMANI.plusWeeks(i), p.getData());
            assertEquals(termine, p.getDataTermineSerie());
            assertEquals(idSerie, p.getIdSerie());
            assertNotNull(p.getId());
            assertTrue(identificatori.add(p.getId()));
            assertEquals(prima.getOraInizio(), p.getOraInizio());
            assertEquals(prima.getOraFine(), p.getOraFine());
            assertEquals(aulaA, p.getAula());
            assertEquals(anna, p.getDocente());
        }
    }

    @Test
    public void serieRichiedeAlmenoSetteGiorni() throws Exception {
        Prenotazione prima = crea(aulaA, anna, DOMANI, 10, 11, 20);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.generaOccorrenze(prima, DOMANI.plusDays(6)));
        assertEquals("dataTermine", errore.getCampo());
        assertEquals(2, gestore.generaOccorrenze(prima, DOMANI.plusDays(7)).size());
    }

    @Test
    public void serieInConflittoSegnalaTutteLeDateESalvaZeroOccorrenze()
            throws Exception {
        Prenotazione seconda = crea(aulaA, luca, DOMANI.plusWeeks(1), 10, 11, 10);
        Prenotazione terza = crea(aulaA, luca, DOMANI.plusWeeks(2), 10, 11, 10);
        gestore.inserisci(seconda);
        gestore.inserisci(terza);
        List<Prenotazione> serie = gestore.generaOccorrenze(
                crea(aulaA, anna, DOMANI, 10, 11, 10), DOMANI.plusWeeks(2));

        SovrapposizioneException errore = assertThrows(
                SovrapposizioneException.class, () -> gestore.inserisciTutte(serie));

        Set<LocalDate> date = new HashSet<>();
        for (Conflitto conflitto : errore.getConflitti()) {
            date.add(conflitto.getData());
        }
        assertEquals(new HashSet<>(Arrays.asList(seconda.getData(), terza.getData())),
                date);
        assertEquals(Arrays.asList(seconda, terza), gestore.getElenco());
    }

    @Test
    public void occorrenzaNonValidaImpedisceInserimentoDiTuttaLaSerie() {
        Prenotazione valida = crea(aulaA, anna, DOMANI, 10, 11, 20);
        Prenotazione invalida = crea(aulaA, anna, DOMANI.plusWeeks(1), 10, 11, 31);
        LocalDate termine = invalida.getData();
        valida.setSerie("serie-1", termine);
        invalida.setSerie("serie-1", termine);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisciTutte(Arrays.asList(valida, invalida)));
        assertEquals("partecipanti", errore.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }

    @Test
    public void cancellaSoloOccorrenzaSceltaESuccessiveDellaStessaSerie()
            throws Exception {
        List<Prenotazione> serie = gestore.generaOccorrenze(
                crea(aulaA, anna, DOMANI, 10, 11, 20), DOMANI.plusWeeks(2));
        List<Prenotazione> altraSerie = gestore.generaOccorrenze(
                crea(aulaB, luca, DOMANI, 11, 12, 20), DOMANI.plusWeeks(1));
        gestore.inserisciTutte(serie);
        gestore.inserisciTutte(altraSerie);

        assertEquals(2, gestore.contaOccorrenzeDaRimuovere(serie.get(1)));
        assertEquals(2, gestore.rimuoviOccorrenzaESuccessive(serie.get(1)));
        assertEquals(Arrays.asList(serie.get(0), altraSerie.get(0), altraSerie.get(1)),
                gestore.getElenco());
    }

    @Test
    public void cancellazioneDiSerieRifiutaUnaSingola() throws Exception {
        Prenotazione singola = crea(aulaA, anna, DOMANI, 10, 11, 20);
        gestore.inserisci(singola);

        assertEquals(0, gestore.contaOccorrenzeDaRimuovere(singola));
        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.rimuoviOccorrenzaESuccessive(singola));
        assertEquals("occorrenze", errore.getCampo());
        assertEquals(Collections.singletonList(singola), gestore.getElenco());
    }

    @Test
    public void modificaEscludeLOriginaleDalControlloDeiConflitti()
            throws Exception {
        Prenotazione originale = crea(aulaA, anna, DOMANI, 10, 12, 20);
        gestore.inserisci(originale);

        gestore.sostituisci(originale, sposta(originale, DOMANI, 11, 13));

        assertEquals(1, gestore.getElenco().size());
        Prenotazione aggiornata = gestore.getElenco().get(0);
        assertEquals(originale.getId(), aggiornata.getId());
        assertEquals(LocalTime.of(11, 0), aggiornata.getOraInizio());
        assertEquals(LocalTime.of(13, 0), aggiornata.getOraFine());
    }

    @Test
    public void modificaInConflittoConservaLaFasciaOriginale() throws Exception {
        Prenotazione originale = crea(aulaA, anna, DOMANI, 10, 11, 20);
        Prenotazione altra = crea(aulaA, luca, DOMANI, 12, 13, 20);
        gestore.inserisci(originale);
        gestore.inserisci(altra);

        assertThrows(SovrapposizioneException.class,
                () -> gestore.sostituisci(originale, sposta(originale, DOMANI, 12, 13)));
        assertEquals(Arrays.asList(originale, altra), gestore.getElenco());
        assertEquals(LocalTime.of(10, 0), gestore.getElenco().get(0).getOraInizio());
    }

    @Test
    public void rifiutaModificaDiPrenotazioneGiaIniziata() {
        Prenotazione inCorso = crea(aulaA, anna, OGGI, 9, 11, 20);
        gestore.ripristina(Collections.singletonList(inCorso));

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.sostituisci(inCorso, sposta(inCorso, DOMANI, 10, 11)));
        assertEquals("oraInizio", errore.getCampo());
        assertEquals(Collections.singletonList(inCorso), gestore.getElenco());
    }

    @Test
    public void modificaOccorrenzaRifiutaDataOltreIlTermine() throws Exception {
        List<Prenotazione> serie = gestore.generaOccorrenze(
                crea(aulaA, anna, DOMANI, 10, 11, 20), DOMANI.plusWeeks(1));
        gestore.inserisciTutte(serie);
        Prenotazione ultima = serie.get(1);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.sostituisci(
                ultima, sposta(ultima, ultima.getDataTermineSerie().plusDays(1), 10, 11)));
        assertEquals("dataTermine", errore.getCampo());
        assertEquals(serie, gestore.getElenco());
    }

    @Test
    public void rimuoveLaSingolaESegnalaUnaSecondaRimozione() throws Exception {
        Prenotazione p = crea(aulaA, anna, DOMANI, 10, 11, 20);
        gestore.inserisci(p);

        gestore.rimuovi(p);

        assertTrue(gestore.getElenco().isEmpty());
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.rimuovi(p));
    }

    @Test
    public void ordinaPerDataOraECodiceAulaECombinaIFiltri() throws Exception {
        Prenotazione prima = crea(aulaB, anna, OGGI, 15, 16, 10);
        Prenotazione a = crea(aulaA, anna, DOMANI, 10, 11, 10);
        Prenotazione b = crea(aulaB, luca, DOMANI, 10, 11, 10);
        Prenotazione dopo = crea(aulaA, luca, DOMANI, 11, 12, 10);
        for (Prenotazione p : Arrays.asList(dopo, b, a, prima)) {
            gestore.inserisci(p);
        }

        assertEquals(Arrays.asList(prima, a, b, dopo), gestore.getElenco());
        assertEquals(gestore.getElenco(), gestore.filtra(null, null));
        assertEquals(Arrays.asList(a, dopo), gestore.filtra(aulaA, null));
        assertEquals(Arrays.asList(prima, a), gestore.filtra(null, anna));
        assertEquals(Collections.singletonList(a), gestore.filtra(aulaA, anna));
    }

    @Test
    public void disponibilitaConsideraFasciaCapienzaEOrdinePerCodice()
            throws Exception {
        Aula piccola = new Aula("C303", "Gamma", "F2", 0, 10);
        List<Aula> candidate = Arrays.asList(piccola, aulaB, aulaA);
        gestore.inserisci(crea(aulaB, anna, DOMANI, 10, 11, 20));

        assertEquals(Collections.singletonList(aulaA), gestore.auleDisponibili(
                candidate, DOMANI, LocalTime.of(10, 0), LocalTime.of(11, 0), 30));
        assertEquals(Arrays.asList(aulaA, aulaB, piccola), gestore.auleDisponibili(
                candidate, DOMANI, LocalTime.of(11, 0), LocalTime.of(12, 0), null));
    }

    @Test
    public void disponibilitaRifiutaCapienzaZeroEFasciaPassata() {
        List<Aula> candidate = Collections.singletonList(aulaA);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.auleDisponibili(
                candidate, DOMANI, LocalTime.of(10, 0), LocalTime.of(11, 0), 0));
        assertEquals("capienzaMinima", errore.getCampo());
        DatiNonValidiException erroreOrario = assertThrows(DatiNonValidiException.class, () -> gestore.auleDisponibili(
                candidate, OGGI, LocalTime.of(9, 0), LocalTime.of(11, 0), null));
        assertEquals("oraInizio", erroreOrario.getCampo());
    }

    @Test
    public void conteggiEMassimoEscludonoLeConcluseERispettanoLaRisorsa() {
        Prenotazione conclusa = crea(aulaA, anna, OGGI, 8, 9, 30);
        Prenotazione inCorso = crea(aulaA, anna, OGGI, 9, 11, 20);
        Prenotazione futura = crea(aulaA, luca, DOMANI, 11, 12, 25);
        Prenotazione altra = crea(aulaB, luca, DOMANI, 14, 15, 40);
        gestore.ripristina(Arrays.asList(conclusa, inCorso, futura, altra));

        assertEquals(2, gestore.contaNonConcluse(aulaA));
        assertEquals(1, gestore.contaNonConcluse(anna));
        assertEquals(25, gestore.maxPartecipantiNonConcluse(aulaA));

        gestore.ripristina(Collections.singletonList(conclusa));
        assertEquals(0, gestore.maxPartecipantiNonConcluse(aulaA));
    }

    @Test
    public void eliminaSoloLeConcluseDellaRisorsaIndicata() {
        Prenotazione passataA = crea(aulaA, anna, OGGI, 8, 9, 20);
        Prenotazione passataB = crea(aulaB, luca, OGGI, 8, 9, 20);
        Prenotazione futura = crea(aulaA, luca, DOMANI, 10, 11, 20);
        gestore.ripristina(Arrays.asList(passataA, passataB, futura));

        gestore.rimuoviConcluse(aulaA);
        assertEquals(Arrays.asList(passataB, futura), gestore.getElenco());

        gestore.rimuoviConcluse(luca);
        assertEquals(Collections.singletonList(futura), gestore.getElenco());
    }

    @Test
    public void distingueICampiObbligatoriDellaPrenotazione() {
        verificaInserimentoNonValido("", null);
        verificaInserimentoNonValido("aula", crea(null, anna, DOMANI, 10, 11, 20));
        verificaInserimentoNonValido("docente", crea(aulaA, null, DOMANI, 10, 11, 20));
        verificaInserimentoNonValido("tipo", new Prenotazione(aulaA, anna, null,
                "Reti", 20, DOMANI, LocalTime.of(10, 0), LocalTime.of(11, 0)));
        verificaInserimentoNonValido("denominazione", new Prenotazione(
                aulaA, anna, TipoAttivita.LEZIONE, " ", 20, DOMANI,
                LocalTime.of(10, 0), LocalTime.of(11, 0)));
    }

    @Test
    public void prenotazioneERicercaSegnalanoLoStessoCampoTemporale() {
        LocalTime inizio = LocalTime.of(10, 0);
        LocalTime fine = LocalTime.of(11, 0);
        verificaCampoTemporale("data", null, inizio, fine);
        verificaCampoTemporale("data", OGGI.minusDays(1), inizio, fine);
        verificaCampoTemporale("oraInizio", DOMANI, null, fine);
        verificaCampoTemporale("oraInizio", DOMANI, inizio.plusSeconds(1), fine);
        verificaCampoTemporale("oraInizio", DOMANI, inizio.plusNanos(1), fine);
        verificaCampoTemporale("oraInizio", DOMANI, LocalTime.of(7, 59), fine);
        verificaCampoTemporale("oraFine", DOMANI, inizio, null);
        verificaCampoTemporale("oraFine", DOMANI, inizio, fine.plusSeconds(1));
        verificaCampoTemporale("oraFine", DOMANI, inizio, fine.plusNanos(1));
        verificaCampoTemporale("oraFine", DOMANI, inizio, LocalTime.of(20, 1));
        verificaCampoTemporale("oraFine", DOMANI, inizio, inizio);
    }

    private void verificaCampoTemporale(String campoAtteso, LocalDate data,
            LocalTime inizio, LocalTime fine) {
        Prenotazione p = new Prenotazione(aulaA, anna, TipoAttivita.LEZIONE,
                "Reti", 20, data, inizio, fine);
        verificaInserimentoNonValido(campoAtteso, p);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.auleDisponibili(Collections.singletonList(aulaA),
                        data, inizio, fine, null));
        assertEquals(campoAtteso, errore.getCampo());
    }

    @Test
    public void serieIncompletaSegnalaOccorrenze() {
        Prenotazione prima = crea(aulaA, anna, DOMANI, 10, 11, 20);
        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisciTutte(Collections.singletonList(prima)));
        assertEquals("occorrenze", errore.getCampo());

        DatiNonValidiException elementoMancante = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisciTutte(Arrays.asList(prima, null)));
        assertEquals("occorrenze", elementoMancante.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }

    @Test
    public void modificaDistingueIdentitaInternaETermineDellaSerie() throws Exception {
        List<Prenotazione> serie = gestore.generaOccorrenze(
                crea(aulaA, anna, DOMANI, 10, 11, 20), DOMANI.plusWeeks(1));
        gestore.inserisciTutte(serie);
        Prenotazione originale = serie.get(0);
        Prenotazione altroId = crea(aulaA, anna, DOMANI, 11, 12, 20);

        DatiNonValidiException identita = assertThrows(DatiNonValidiException.class,
                () -> gestore.sostituisci(originale, altroId));
        assertEquals("", identita.getCampo());

        Prenotazione nuovoTermine = sposta(originale, DOMANI, 11, 12);
        nuovoTermine.setSerie(originale.getIdSerie(), DOMANI.plusWeeks(2));
        DatiNonValidiException termine = assertThrows(DatiNonValidiException.class,
                () -> gestore.sostituisci(originale, nuovoTermine));
        assertEquals("dataTermine", termine.getCampo());
        assertEquals(serie, gestore.getElenco());
    }

    private Prenotazione crea(Aula aula, Docente docente, LocalDate data,
            int inizio, int fine, int partecipanti) {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Reti",
                partecipanti, data, LocalTime.of(inizio, 0), LocalTime.of(fine, 0));
    }

    private Prenotazione sposta(Prenotazione p, LocalDate data, int inizio, int fine) {
        Prenotazione nuova = new Prenotazione(p.getId(), p.getAula(), p.getDocente(),
                p.getTipo(), p.getDenominazione(), p.getPartecipanti(), data,
                LocalTime.of(inizio, 0), LocalTime.of(fine, 0));
        nuova.setSerie(p.getIdSerie(), p.getDataTermineSerie());
        return nuova;
    }

    private void verificaInserimentoNonValido(String campoAtteso, Prenotazione p) {
        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.inserisci(p));
        assertEquals(campoAtteso, errore.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }

    private void verificaConflitto(Aula aula, Docente docente, CausaConflitto causa)
            throws Exception {
        Prenotazione esistente = crea(aulaA, anna, DOMANI, 10, 12, 20);
        gestore.inserisci(esistente);
        Prenotazione candidata = crea(aula, docente, DOMANI, 11, 13, 20);

        SovrapposizioneException errore = assertThrows(
                SovrapposizioneException.class, () -> gestore.inserisci(candidata));

        assertTrue(errore.getConflitti().stream().anyMatch(conflitto ->
                conflitto.getCausa() == causa
                && DOMANI.equals(conflitto.getData())
                && conflitto.getPrenotazioniInConflitto().contains(esistente)));
        assertEquals(Collections.singletonList(esistente), gestore.getElenco());
    }
}
