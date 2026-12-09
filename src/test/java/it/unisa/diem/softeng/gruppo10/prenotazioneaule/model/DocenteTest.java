/**
 * @file DocenteTest.java
 * @brief Test di unita per la classe Docente.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DocenteTest {

    private Docente docente;

    @BeforeEach
    public void setUp() {
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    // ---------- Costruttori e getter ----------

    @Test
    public void costruttoreInizializzaICampiAnagrafici() {
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    @Test
    public void costruttorePubblicoGeneraUnIdNonNullo() {
        assertNotNull(docente.getId());
    }

    @Test
    public void dueDocentiNuoviHannoIdDiversi() {
        Docente altro = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
        assertNotEquals(docente.getId(), altro.getId());
    }

    @Test
    public void costruttoreConIdConservaLIdRicevuto() {
        UUID id = UUID.randomUUID();
        Docente ricostruito = new Docente(id, "mario.rossi@unisa.it", "Mario", "Rossi");
        assertEquals(id, ricostruito.getId());
        assertEquals("mario.rossi@unisa.it", ricostruito.getEmail());
        assertEquals("Mario", ricostruito.getNome());
        assertEquals("Rossi", ricostruito.getCognome());
    }

    // ---------- Setter (FI7) ----------

    @Test
    public void setEmailAggiornaLEmail() {
        docente.setEmail("m.rossi@unisa.it");
        assertEquals("m.rossi@unisa.it", docente.getEmail());
    }

    @Test
    public void setNomeAggiornaIlNome() {
        docente.setNome("Marco");
        assertEquals("Marco", docente.getNome());
    }

    @Test
    public void setCognomeAggiornaIlCognome() {
        docente.setCognome("Russo");
        assertEquals("Russo", docente.getCognome());
    }

    /**
     * @brief Verifica che la modifica dell'e-mail non cambi l'identificatore del docente (`FI7`).
     *
     * E il motivo per cui `Docente` ha un `id` interno: le prenotazioni restano collegate
     * allo stesso docente anche dopo il cambio di e-mail.
     */
    @Test
    public void modificaDellEmailNonCambiaLId() {
        UUID idPrima = docente.getId();
        docente.setEmail("m.rossi@unisa.it");
        docente.setNome("Marco");
        docente.setCognome("Russo");
        assertEquals(idPrima, docente.getId());
    }

    // ---------- compareTo (FI9) ----------

    @Test
    public void compareToOrdinaPerCognome() {
        Docente bianchi = new Docente("z@unisa.it", "Zeno", "Bianchi");
        assertTrue(bianchi.compareTo(docente) < 0);
        assertTrue(docente.compareTo(bianchi) > 0);
    }

    @Test
    public void compareToAParitaDiCognomeOrdinaPerNome() {
        Docente anna = new Docente("z@unisa.it", "Anna", "Rossi");
        assertTrue(anna.compareTo(docente) < 0);
    }

    @Test
    public void compareToAParitaDiCognomeENomeOrdinaPerEmail() {
        Docente omonimo = new Docente("a.rossi@unisa.it", "Mario", "Rossi");
        assertTrue(omonimo.compareTo(docente) < 0);
        assertTrue(docente.compareTo(omonimo) > 0);
    }

    @Test
    public void compareToStessiDatiRestituisceZero() {
        Docente stessiDati = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        assertEquals(0, docente.compareTo(stessiDati));
    }

    @Test
    public void compareToIgnoraMaiuscoleEMinuscole() {
        Docente maiuscolo = new Docente("MARIO.ROSSI@UNISA.IT", "MARIO", "ROSSI");
        assertEquals(0, docente.compareTo(maiuscolo));
    }

    @Test
    public void ordinamentoElencoPerCognomeNomeEmail() {
        Docente verdi = new Docente("l.verdi@unisa.it", "Luca", "Verdi");
        Docente rossiB = new Docente("b.rossi@unisa.it", "Mario", "Rossi");
        Docente rossiA = new Docente("a.rossi@unisa.it", "Mario", "Rossi");
        Docente bianchi = new Docente("a.bianchi@unisa.it", "Anna", "bianchi");
        List<Docente> elenco = new ArrayList<>();
        elenco.add(verdi);
        elenco.add(rossiB);
        elenco.add(rossiA);
        elenco.add(bianchi);

        Collections.sort(elenco);

        assertEquals("a.bianchi@unisa.it", elenco.get(0).getEmail());
        assertEquals("a.rossi@unisa.it", elenco.get(1).getEmail());
        assertEquals("b.rossi@unisa.it", elenco.get(2).getEmail());
        assertEquals("l.verdi@unisa.it", elenco.get(3).getEmail());
    }

    // ---------- Serializzazione (ED4) ----------

    /**
     * @brief Verifica che un docente serializzato e poi riletto mantenga dati e identificatore.
     *
     * L'archivio viene salvato su file tramite serializzazione Java (`ED4`): oltre ai dati
     * anagrafici deve conservarsi anche l'`id`, altrimenti le prenotazioni ricaricate
     * non ritroverebbero il proprio docente (`FI7`).
     */
    @Test
    public void docenteSerializzatoERilettoMantieneDatiEId() throws Exception {
        // Scrive il docente in un buffer di byte, come farebbe PersistenzaSuFile su file.
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(buffer)) {
            out.writeObject(docente);
        }
        // Rilegge il docente dallo stesso buffer.
        Docente riletto;
        try (ObjectInputStream in = new ObjectInputStream(
                new ByteArrayInputStream(buffer.toByteArray()))) {
            riletto = (Docente) in.readObject();
        }
        // Tutti i dati letti, compreso l'id, devono coincidere con quelli originali.
        assertEquals(docente.getId(), riletto.getId());
        assertEquals(docente.getEmail(), riletto.getEmail());
        assertEquals(docente.getNome(), riletto.getNome());
        assertEquals(docente.getCognome(), riletto.getCognome());
    }
}