/**
 * @file ConflittoTest.java
 * @brief Test di unita per la classe Conflitto.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ConflittoTest {

    private LocalDate giorno;
    private Prenotazione mattina;
    private Prenotazione pomeriggio;
    private List<Prenotazione> esistenti;

    @BeforeEach
    public void setUp() {
        Aula aula = new Aula("P1", "Aula P1", "Edificio F", 0, 50);
        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        giorno = LocalDate.of(2026, 12, 15);
        mattina = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi", 30,
                giorno, LocalTime.of(9, 0), LocalTime.of(11, 0));
        pomeriggio = new Prenotazione(aula, docente, TipoAttivita.ESAME, "Fisica", 20,
                giorno, LocalTime.of(14, 0), LocalTime.of(16, 0));
        esistenti = new ArrayList<>();
        esistenti.add(mattina);
        esistenti.add(pomeriggio);
    }

    // ---------- Costruttore e getter (FI25) ----------

    @Test
    public void costruttoreInizializzaCausaEData() {
        Conflitto conflitto = new Conflitto(CausaConflitto.AULA_OCCUPATA, giorno, esistenti);
        assertEquals(CausaConflitto.AULA_OCCUPATA, conflitto.getCausa());
        assertEquals(giorno, conflitto.getData());
    }

    @Test
    public void getPrenotazioniInConflittoRestituisceLePrenotazioniNelloStessoOrdine() {
        Conflitto conflitto = new Conflitto(CausaConflitto.ENTRAMBI, giorno, esistenti);
        List<Prenotazione> risultato = conflitto.getPrenotazioniInConflitto();
        assertEquals(2, risultato.size());
        assertSame(mattina, risultato.get(0));
        assertSame(pomeriggio, risultato.get(1));
    }

    @Test
    public void ogniCausaVieneConservata() {
        for (CausaConflitto causa : CausaConflitto.values()) {
            Conflitto conflitto = new Conflitto(causa, giorno, esistenti);
            assertEquals(causa, conflitto.getCausa());
        }
    }

    // ---------- Immutabilita ----------

    /**
     * @brief Verifica la copia difensiva: modificare la lista passata al costruttore
     *        non deve cambiare il conflitto.
     */
    @Test
    public void modificareLaListaOriginaleNonCambiaIlConflitto() {
        Conflitto conflitto = new Conflitto(CausaConflitto.DOCENTE_IMPEGNATO, giorno, esistenti);

        esistenti.clear();

        assertEquals(2, conflitto.getPrenotazioniInConflitto().size());
    }

    /**
     * @brief Verifica che la lista restituita non permetta di modificare il conflitto.
     */
    @Test
    public void getPrenotazioniInConflittoRestituisceUnaListaNonModificabile() {
        Conflitto conflitto = new Conflitto(CausaConflitto.AULA_OCCUPATA, giorno, esistenti);
        List<Prenotazione> restituita = conflitto.getPrenotazioniInConflitto();
        assertThrows(UnsupportedOperationException.class, () -> restituita.add(mattina));
        assertThrows(UnsupportedOperationException.class, () -> restituita.remove(0));
    }
}