/**
 * @file AulaTest.java
 * @brief Test di unita per la classe Aula.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AulaTest {

    private Aula aula;

    @BeforeEach
    public void setUp() {
        aula = new Aula("P1", "Aula P1", "Edificio F", 0, 50);
    }

    // ---------- Costruttore e getter ----------

    @Test
    public void costruttoreInizializzaTuttiICampi() {
        assertEquals("P1", aula.getCodice());
        assertEquals("Aula P1", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(50, aula.getCapienza());
    }

    @Test
    public void pianoInterratoNegativoAccettato() {
        Aula interrata = new Aula("S1", "Laboratorio S1", "Edificio F", -1, 20);
        assertEquals(-1, interrata.getPiano());
    }

    // ---------- Setter (FI2) ----------

    @Test
    public void setNomeAggiornaIlNome() {
        aula.setNome("Aula Magna");
        assertEquals("Aula Magna", aula.getNome());
    }

    @Test
    public void setEdificioAggiornaLEdificio() {
        aula.setEdificio("Edificio E");
        assertEquals("Edificio E", aula.getEdificio());
    }

    @Test
    public void setPianoAggiornaIlPiano() {
        aula.setPiano(2);
        assertEquals(2, aula.getPiano());
    }

    @Test
    public void setCapienzaAggiornaLaCapienza() {
        aula.setCapienza(120);
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void iSetterNonModificanoIlCodice() {
        aula.setNome("Altro nome");
        aula.setEdificio("Altro edificio");
        aula.setPiano(3);
        aula.setCapienza(10);
        assertEquals("P1", aula.getCodice());
    }

    // ---------- compareTo (FI4) ----------

    @Test
    public void compareToCodiceMinoreRestituisceNegativo() {
        Aula a = new Aula("A1", "Aula A1", "Edificio F", 0, 30);
        Aula b = new Aula("B1", "Aula B1", "Edificio F", 0, 30);
        assertTrue(a.compareTo(b) < 0);
    }

    @Test
    public void compareToCodiceMaggioreRestituiscePositivo() {
        Aula a = new Aula("A1", "Aula A1", "Edificio F", 0, 30);
        Aula b = new Aula("B1", "Aula B1", "Edificio F", 0, 30);
        assertTrue(b.compareTo(a) > 0);
    }

    @Test
    public void compareToStessoCodiceRestituisceZero() {
        Aula altra = new Aula("P1", "Nome diverso", "Edificio E", 1, 10);
        assertEquals(0, aula.compareTo(altra));
    }

    @Test
    public void compareToIgnoraMaiuscoleEMinuscole() {
        Aula minuscola = new Aula("p1", "Aula P1", "Edificio F", 0, 50);
        assertEquals(0, aula.compareTo(minuscola));
    }

    @Test
    public void ordinamentoElencoPerCodiceCaseInsensitive() {
        Aula c = new Aula("c2", "Aula C2", "Edificio F", 0, 30);
        Aula a = new Aula("A1", "Aula A1", "Edificio F", 0, 30);
        Aula b = new Aula("b1", "Aula B1", "Edificio F", 0, 30);
        List<Aula> elenco = new ArrayList<>();
        elenco.add(c);
        elenco.add(a);
        elenco.add(b);

        Collections.sort(elenco);

        assertEquals("A1", elenco.get(0).getCodice());
        assertEquals("b1", elenco.get(1).getCodice());
        assertEquals("c2", elenco.get(2).getCodice());
    }
        /**
     * @brief Verifica che un'aula serializzata e poi riletta mantenga i propri dati.
     *
     * L'archivio viene salvato su file tramite serializzazione Java (`ED4`), quindi
     * `Aula` deve poter essere scritta e riletta senza perdere informazioni. Il test usa
     * un buffer in memoria al posto di un file: se in futuro venisse aggiunto ad `Aula`
     * un campo non serializzabile, la scrittura fallirebbe e il test lo segnalerebbe.
     */
        /**
     * @brief Verifica che un'aula serializzata e poi riletta mantenga tutti i propri dati.
     *
     * L'archivio viene salvato su file tramite serializzazione Java (`ED4`), quindi
     * `Aula` deve poter essere scritta e riletta senza perdere informazioni. Il test usa
     * un buffer in memoria al posto di un file: se in futuro venisse aggiunto ad `Aula`
     * un campo non serializzabile, la scrittura fallirebbe e il test lo segnalerebbe.
     */
    @Test
    public void aulaSerializzataERilettaMantieneIDati() throws Exception {
        // Piano diverso da 0: un campo perso verrebbe riletto come 0 e il test lo rileverebbe.
        Aula originale = new Aula("P1", "Aula P1", "Edificio F", 2, 50);

        // Scrive l'aula in un buffer di byte, come farebbe PersistenzaSuFile su file.
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        try (java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(buffer)) {
            out.writeObject(originale);
        }
        // Rilegge l'aula dallo stesso buffer.
        Aula riletta;
        try (java.io.ObjectInputStream in = new java.io.ObjectInputStream(
                new java.io.ByteArrayInputStream(buffer.toByteArray()))) {
            riletta = (Aula) in.readObject();
        }
        // Tutti i dati letti devono coincidere con quelli dell'aula originale.
        assertEquals(originale.getCodice(), riletta.getCodice());
        assertEquals(originale.getNome(), riletta.getNome());
        assertEquals(originale.getEdificio(), riletta.getEdificio());
        assertEquals(originale.getPiano(), riletta.getPiano());
        assertEquals(originale.getCapienza(), riletta.getCapienza());
    }
}