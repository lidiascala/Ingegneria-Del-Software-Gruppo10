package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari JUnit 5 per la classe {@link CalcolatoreAlternative}.
 */
public class CalcolatoreAlternativeTest {

    private static final LocalDate OGGI = LocalDate.of(2026, 12, 10);
    private static final LocalDate DATA_FUTURA = LocalDate.of(2026, 12, 20);

    private Configurazione configurazione;
    private Clock orologioFisso;
    private GestoreAule gestoreAule;
    private GestorePrenotazioni gestorePrenotazioni;
    private CalcolatoreAlternative calcolatore;

    private Aula aulaPrincipale;
    private Docente docente1;
    private Docente docente2;

    @BeforeEach
    public void setUp() throws Exception {
        configurazione = new Configurazione(
                LocalTime.of(8, 0),
                LocalTime.of(20, 0),
                Collections.singleton("@unisa.it")
        );
        orologioFisso = creaClockFisso(OGGI, LocalTime.of(9, 0));

        gestoreAule = new GestoreAule();
        gestorePrenotazioni = new GestorePrenotazioni(configurazione, orologioFisso);
        calcolatore = new CalcolatoreAlternative(gestoreAule, gestorePrenotazioni, configurazione);

        aulaPrincipale = new Aula("A1", "Aula 1", "Edificio F2", 0, 100);
        gestoreAule.inserisci(aulaPrincipale);

        docente1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docente2 = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");
    }

    private Clock creaClockFisso(LocalDate data, LocalTime ora) {
        ZoneId zona = ZoneId.systemDefault();
        return Clock.fixed(LocalDateTime.of(data, ora).atZone(zona).toInstant(), zona);
    }

    private Prenotazione trovaAlternativaAula(List<Prenotazione> alternative, Prenotazione richiesta) {
        for (Prenotazione alt : alternative) {
            if (!alt.getAula().getCodice().equalsIgnoreCase(richiesta.getAula().getCodice())) {
                return alt;
            }
        }
        return null;
    }

    private Prenotazione trovaAlternativaFascia(List<Prenotazione> alternative, Prenotazione richiesta) {
        for (Prenotazione alt : alternative) {
            if (alt.getAula().getCodice().equalsIgnoreCase(richiesta.getAula().getCodice())) {
                return alt;
            }
        }
        return null;
    }

    @Test
    public void testCostruttoreECalcolaRifiutanoNull() {
        assertThrows(RuntimeException.class,
                () -> new CalcolatoreAlternative(null, gestorePrenotazioni, configurazione));
        assertThrows(RuntimeException.class,
                () -> new CalcolatoreAlternative(gestoreAule, null, configurazione));
        assertThrows(RuntimeException.class,
                () -> new CalcolatoreAlternative(gestoreAule, gestorePrenotazioni, null));

        Prenotazione richiesta = new Prenotazione(
                aulaPrincipale, docente1, TipoAttivita.LEZIONE, "Analisi",
                30, DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        Conflitto conflitto = new Conflitto(
                CausaConflitto.AULA_OCCUPATA, DATA_FUTURA, Collections.singletonList(richiesta)
        );

        assertThrows(RuntimeException.class, () -> calcolatore.calcola(null, conflitto, null));
        assertThrows(RuntimeException.class, () -> calcolatore.calcola(richiesta, null, null));
    }

    @Test
    public void testConflittoSoloAulaProponeAulaCapienzaMinimaEFasciaSuccessiva() throws Exception {
        Aula aulaTroppoPiccola = new Aula("A2", "Aula Piccola", "Edificio F2", 0, 40);
        Aula aulaGrande = new Aula("A3", "Aula Grande", "Edificio F2", 1, 80);
        Aula aulaOttimale = new Aula("A4", "Aula Ottimale", "Edificio F2", 1, 60);
        gestoreAule.inserisci(aulaTroppoPiccola);
        gestoreAule.inserisci(aulaGrande);
        gestoreAule.inserisci(aulaOttimale);

        Prenotazione esistente = new Prenotazione(
                aulaPrincipale, docente2, TipoAttivita.LEZIONE, "Fisica",
                50, DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        gestorePrenotazioni.inserisci(esistente);

        Prenotazione richiesta = new Prenotazione(
                aulaPrincipale, docente1, TipoAttivita.LEZIONE, "Ingegneria del Software",
                50, DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        Conflitto conflitto = new Conflitto(
                CausaConflitto.AULA_OCCUPATA, DATA_FUTURA, Collections.singletonList(esistente)
        );

        List<Prenotazione> alternative = calcolatore.calcola(richiesta, conflitto, null);

        assertEquals(2, alternative.size());

        Prenotazione altAula = trovaAlternativaAula(alternative, richiesta);
        assertNotNull(altAula);
        assertEquals("A4", altAula.getAula().getCodice());
        assertEquals(DATA_FUTURA, altAula.getData());
        assertEquals(LocalTime.of(10, 0), altAula.getOraInizio());
        assertEquals(LocalTime.of(12, 0), altAula.getOraFine());

        Prenotazione altFascia = trovaAlternativaFascia(alternative, richiesta);
        assertNotNull(altFascia);
        assertEquals("A1", altFascia.getAula().getCodice());
        assertEquals(DATA_FUTURA, altFascia.getData());
        assertEquals(LocalTime.of(12, 0), altFascia.getOraInizio());
        assertEquals(LocalTime.of(14, 0), altFascia.getOraFine());
    }

    @Test
    public void testAulaAlternativaAParitaDiCapienzaSceglieCodiceAlfabeticoMinore() throws Exception {
        Aula aulaC2 = new Aula("C2", "Aula C2", "Edificio F2", 0, 60);
        Aula aulaB1 = new Aula("b1", "Aula B1", "Edificio F2", 0, 60);
        gestoreAule.inserisci(aulaC2);
        gestoreAule.inserisci(aulaB1);

        Prenotazione esistente = new Prenotazione(
                aulaPrincipale, docente2, TipoAttivita.LEZIONE, "Fisica",
                30, DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        gestorePrenotazioni.inserisci(esistente);

        Prenotazione richiesta = new Prenotazione(
                aulaPrincipale, docente1, TipoAttivita.LEZIONE, "Algoritmi",
                50, DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        Conflitto conflitto = new Conflitto(
                CausaConflitto.AULA_OCCUPATA, DATA_FUTURA, Collections.singletonList(esistente)
        );

        List<Prenotazione> alternative = calcolatore.calcola(richiesta, conflitto, null);
        Prenotazione altAula = trovaAlternativaAula(alternative, richiesta);

        assertNotNull(altAula);
        assertEquals("b1", altAula.getAula().getCodice());
    }

    @Test
    public void testConflittoSoloDocenteNonProponeAulaAlternativa() throws Exception {
        Aula altraAula = new Aula("A2", "Aula 2", "Edificio F2", 0, 100);
        gestoreAule.inserisci(altraAula);

        Prenotazione impegnoDocente = new Prenotazione(
                altraAula, docente1, TipoAttivita.ESAME, "Esame Reti",
                40, DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(11, 30)
        );
        gestorePrenotazioni.inserisci(impegnoDocente);

        Prenotazione richiesta = new Prenotazione(
                aulaPrincipale, docente1, TipoAttivita.LEZIONE, "Sistemi Operativi",
                40, DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        Conflitto conflitto = new Conflitto(
                CausaConflitto.DOCENTE_IMPEGNATO, DATA_FUTURA, Collections.singletonList(impegnoDocente)
        );

        List<Prenotazione> alternative = calcolatore.calcola(richiesta, conflitto, null);

        assertEquals(1, alternative.size());
        assertNull(trovaAlternativaAula(alternative, richiesta));

        Prenotazione altFascia = trovaAlternativaFascia(alternative, richiesta);
        assertNotNull(altFascia);
        assertEquals(LocalTime.of(11, 30), altFascia.getOraInizio());
        assertEquals(LocalTime.of(13, 30), altFascia.getOraFine());
    }

    @Test
    public void testConflittoEntrambiTrovaPrimaFasciaLiberaConPrecisioneAlMinuto() throws Exception {
        Aula altraAula = new Aula("A2", "Aula 2", "Edificio F2", 0, 100);
        gestoreAule.inserisci(altraAula);

        Prenotazione occupazioneAula = new Prenotazione(
                aulaPrincipale, docente2, TipoAttivita.LEZIONE, "Analisi",
                40, DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(11, 15)
        );
        Prenotazione impegnoDocente = new Prenotazione(
                altraAula, docente1, TipoAttivita.SEMINARIO, "Seminario",
                20, DATA_FUTURA, LocalTime.of(11, 0), LocalTime.of(12, 5)
        );
        gestorePrenotazioni.inserisci(occupazioneAula);
        gestorePrenotazioni.inserisci(impegnoDocente);

        Prenotazione richiesta = new Prenotazione(
                aulaPrincipale, docente1, TipoAttivita.LEZIONE, "Basi di Dati",
                30, DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(11, 0)
        );
        Conflitto conflitto = new Conflitto(
                CausaConflitto.ENTRAMBI, DATA_FUTURA, Collections.singletonList(occupazioneAula)
        );

        List<Prenotazione> alternative = calcolatore.calcola(richiesta, conflitto, null);

        assertEquals(1, alternative.size());
        assertNull(trovaAlternativaAula(alternative, richiesta));

        Prenotazione altFascia = trovaAlternativaFascia(alternative, richiesta);
        assertNotNull(altFascia);
        assertEquals(LocalTime.of(12, 5), altFascia.getOraInizio());
        assertEquals(LocalTime.of(13, 5), altFascia.getOraFine());
    }

    @Test
    public void testFasciaAlternativaRiparteDaOrarioMinimoSeSeraOccupata() throws Exception {
        Prenotazione serale = new Prenotazione(
                aulaPrincipale, docente2, TipoAttivita.LEZIONE, "Corso Serale",
                30, DATA_FUTURA, LocalTime.of(18, 0), LocalTime.of(20, 0)
        );
        gestorePrenotazioni.inserisci(serale);

        Prenotazione richiesta = new Prenotazione(
                aulaPrincipale, docente1, TipoAttivita.LEZIONE, "Laboratorio",
                30, DATA_FUTURA, LocalTime.of(18, 0), LocalTime.of(20, 0)
        );
        Conflitto conflitto = new Conflitto(
                CausaConflitto.AULA_OCCUPATA, DATA_FUTURA, Collections.singletonList(serale)
        );

        List<Prenotazione> alternative = calcolatore.calcola(richiesta, conflitto, null);

        assertEquals(1, alternative.size());
        Prenotazione altFascia = trovaAlternativaFascia(alternative, richiesta);
        assertNotNull(altFascia);
        assertEquals(LocalTime.of(8, 0), altFascia.getOraInizio());
        assertEquals(LocalTime.of(10, 0), altFascia.getOraFine());
    }

    @Test
    public void testFasciaAlternativaOggiRispettaMomentoCorrenteFI22_3() throws Exception {
        Clock clockMezzaMattina = creaClockFisso(OGGI, LocalTime.of(10, 30));
        GestorePrenotazioni gpOggi = new GestorePrenotazioni(configurazione, clockMezzaMattina);
        CalcolatoreAlternative calcOggi = new CalcolatoreAlternative(gestoreAule, gpOggi, configurazione);

        Prenotazione serale = new Prenotazione(
                aulaPrincipale, docente2, TipoAttivita.LEZIONE, "Corso Serale",
                30, OGGI, LocalTime.of(18, 0), LocalTime.of(20, 0)
        );
        gpOggi.inserisci(serale);

        Prenotazione richiesta = new Prenotazione(
                aulaPrincipale, docente1, TipoAttivita.LEZIONE, "Corso Recupero",
                30, OGGI, LocalTime.of(18, 0), LocalTime.of(20, 0)
        );
        Conflitto conflitto = new Conflitto(
                CausaConflitto.AULA_OCCUPATA, OGGI, Collections.singletonList(serale)
        );

        List<Prenotazione> alternative = calcOggi.calcola(richiesta, conflitto, null);

        assertEquals(1, alternative.size());
        Prenotazione altFascia = trovaAlternativaFascia(alternative, richiesta);
        assertNotNull(altFascia);
        assertFalse(altFascia.getInizio().isBefore(gpOggi.adesso()));
        assertEquals(LocalTime.of(10, 30), altFascia.getOraInizio());
        assertEquals(LocalTime.of(12, 30), altFascia.getOraFine());
    }

    @Test
    public void testNessunaAlternativaDisponibileRestituisceListaVuota() throws Exception {
        Prenotazione giornataIntera = new Prenotazione(
                aulaPrincipale, docente2, TipoAttivita.SEMINARIO, "Convegno",
                50, DATA_FUTURA, LocalTime.of(8, 0), LocalTime.of(20, 0)
        );
        gestorePrenotazioni.inserisci(giornataIntera);

        Prenotazione richiesta = new Prenotazione(
                aulaPrincipale, docente1, TipoAttivita.LEZIONE, "Programmazione",
                50, DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        Conflitto conflitto = new Conflitto(
                CausaConflitto.AULA_OCCUPATA, DATA_FUTURA, Collections.singletonList(giornataIntera)
        );

        List<Prenotazione> alternative = calcolatore.calcola(richiesta, conflitto, null);

        assertNotNull(alternative);
        assertTrue(alternative.isEmpty());
    }

    @Test
    public void testCalcolaInModificaEscludePrenotazioneOriginale() throws Exception {
        Prenotazione mattina = new Prenotazione(
                aulaPrincipale, docente2, TipoAttivita.LEZIONE, "Mattina",
                20, DATA_FUTURA, LocalTime.of(8, 0), LocalTime.of(12, 0)
        );
        Prenotazione originale = new Prenotazione(
                aulaPrincipale, docente1, TipoAttivita.LEZIONE, "Originale",
                20, DATA_FUTURA, LocalTime.of(12, 0), LocalTime.of(14, 0)
        );
        Prenotazione pomeriggio = new Prenotazione(
                aulaPrincipale, docente2, TipoAttivita.LEZIONE, "Pomeriggio",
                20, DATA_FUTURA, LocalTime.of(14, 0), LocalTime.of(20, 0)
        );
        gestorePrenotazioni.inserisci(mattina);
        gestorePrenotazioni.inserisci(originale);
        gestorePrenotazioni.inserisci(pomeriggio);

        // Il docente tenta di spostare 'originale' su 10:00-12:00 (occupata da 'mattina')
        Prenotazione richiestaModifica = originale.conNuoviOrari(
                DATA_FUTURA, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        Conflitto conflitto = new Conflitto(
                CausaConflitto.AULA_OCCUPATA, DATA_FUTURA, Collections.singletonList(mattina)
        );

        List<Prenotazione> alternative = calcolatore.calcola(richiestaModifica, conflitto, originale);

        assertEquals(1, alternative.size());
        Prenotazione altFascia = trovaAlternativaFascia(alternative, richiestaModifica);
        assertNotNull(altFascia);
        assertEquals(LocalTime.of(12, 0), altFascia.getOraInizio());
        assertEquals(LocalTime.of(14, 0), altFascia.getOraFine());
    }
}