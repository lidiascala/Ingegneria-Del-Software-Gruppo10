package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari JUnit 5 per la classe {@link DatiArchivio}.
 */
public class DatiArchivioTest {

    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;
    private Prenotazione prenotazioneSingola;
    private Prenotazione prenotazioneSerie;
    private List<Aula> aule;
    private List<Docente> docenti;
    private List<Prenotazione> prenotazioni;

    @BeforeEach
    public void setUp() {
        aula1 = new Aula("F1", "Aula Magna", "Edificio F2", 0, 120);
        aula2 = new Aula("L2", "Laboratorio Informatica", "Edificio F3", -1, 40);

        docente1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        docente2 = new Docente("l.bianchi@unisa.it", "Laura", "Bianchi");

        LocalDate data1 = LocalDate.of(2026, 12, 20);
        LocalDate data2 = LocalDate.of(2026, 12, 21);
        LocalDate termineSerie = LocalDate.of(2027, 1, 18);

        prenotazioneSingola = new Prenotazione(
                aula1, docente1, TipoAttivita.LEZIONE, "Ingegneria del Software",
                80, data1, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        prenotazioneSerie = new Prenotazione(
                aula1, docente1, TipoAttivita.SEMINARIO, "Seminario Qualita",
                50, data2, LocalTime.of(14, 0), LocalTime.of(16, 0)
        );
        prenotazioneSerie.setSerie("SERIE-001", termineSerie);

        aule = new ArrayList<>();
        aule.add(aula1);
        aule.add(aula2);

        docenti = new ArrayList<>();
        docenti.add(docente1);
        docenti.add(docente2);

        prenotazioni = new ArrayList<>();
        prenotazioni.add(prenotazioneSingola);
        prenotazioni.add(prenotazioneSerie);
    }

    @Test
    public void testCostruttoreEGetterValidi() {
        DatiArchivio dati = new DatiArchivio(aule, docenti, prenotazioni);

        assertEquals(2, dati.getAule().size());
        assertEquals(2, dati.getDocenti().size());
        assertEquals(2, dati.getPrenotazioni().size());
        assertEquals("F1", dati.getAule().get(0).getCodice());
        assertEquals("m.rossi@unisa.it", dati.getDocenti().get(0).getEmail());
        assertEquals("Ingegneria del Software", dati.getPrenotazioni().get(0).getDenominazione());
    }

    @Test
    public void testCostruttoreArchivioVuoto() {
        DatiArchivio dati = new DatiArchivio(
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );

        assertNotNull(dati.getAule());
        assertNotNull(dati.getDocenti());
        assertNotNull(dati.getPrenotazioni());
        assertTrue(dati.getAule().isEmpty());
        assertTrue(dati.getDocenti().isEmpty());
        assertTrue(dati.getPrenotazioni().isEmpty());
    }

    @Test
    public void testCostruttoreIsolaListeInIngresso() {
        DatiArchivio dati = new DatiArchivio(aule, docenti, prenotazioni);

        aule.clear();
        docenti.clear();
        prenotazioni.clear();

        assertEquals(2, dati.getAule().size());
        assertEquals(2, dati.getDocenti().size());
        assertEquals(2, dati.getPrenotazioni().size());
    }

    @Test
    public void testCostruttoreRifiutaListeNulle() {
        assertThrows(RuntimeException.class, () -> new DatiArchivio(null, docenti, prenotazioni));
        assertThrows(RuntimeException.class, () -> new DatiArchivio(aule, null, prenotazioni));
        assertThrows(RuntimeException.class, () -> new DatiArchivio(aule, docenti, null));
    }

    @Test
    public void testCopiaProfondaDuplicaAuleEDocentiPreservandoIdEIsolamento() {
        DatiArchivio originale = new DatiArchivio(aule, docenti, prenotazioni);
        DatiArchivio copia = originale.copiaProfonda();

        assertNotSame(originale, copia);
        assertNotSame(originale.getAule(), copia.getAule());
        assertNotSame(originale.getDocenti(), copia.getDocenti());
        assertNotSame(originale.getPrenotazioni(), copia.getPrenotazioni());

        Aula aulaCopia = copia.getAule().get(0);
        Docente docenteCopia = copia.getDocenti().get(0);

        assertNotSame(aula1, aulaCopia);
        assertNotSame(docente1, docenteCopia);
        assertEquals(docente1.getId(), docenteCopia.getId());

        // Simula una mutazione in memoria prima di un eventuale rollback (FI26.4)
        aula1.setNome("Nome Modificato");
        aula1.setEdificio("Edificio Altro");
        aula1.setPiano(3);
        aula1.setCapienza(10);

        docente1.setEmail("altro@unisa.it");
        docente1.setNome("Luigi");
        docente1.setCognome("Verdi");

        assertEquals("F1", aulaCopia.getCodice());
        assertEquals("Aula Magna", aulaCopia.getNome());
        assertEquals("Edificio F2", aulaCopia.getEdificio());
        assertEquals(0, aulaCopia.getPiano());
        assertEquals(120, aulaCopia.getCapienza());

        assertEquals("m.rossi@unisa.it", docenteCopia.getEmail());
        assertEquals("Mario", docenteCopia.getNome());
        assertEquals("Rossi", docenteCopia.getCognome());
    }

    @Test
    public void testCopiaProfondaRicollegaGrafoPrenotazioniESerie() {
        DatiArchivio originale = new DatiArchivio(aule, docenti, prenotazioni);
        DatiArchivio copia = originale.copiaProfonda();

        Aula aulaCopia = copia.getAule().get(0);
        Docente docenteCopia = copia.getDocenti().get(0);
        Prenotazione singolaCopia = copia.getPrenotazioni().get(0);
        Prenotazione serieCopia = copia.getPrenotazioni().get(1);

        assertNotSame(prenotazioneSingola, singolaCopia);
        assertNotSame(prenotazioneSerie, serieCopia);

        // Verifica preservazione UUID e campi della prenotazione singola
        assertEquals(prenotazioneSingola.getId(), singolaCopia.getId());
        assertEquals(TipoAttivita.LEZIONE, singolaCopia.getTipo());
        assertEquals("Ingegneria del Software", singolaCopia.getDenominazione());
        assertEquals(80, singolaCopia.getPartecipanti());
        assertEquals(prenotazioneSingola.getData(), singolaCopia.getData());
        assertEquals(prenotazioneSingola.getOraInizio(), singolaCopia.getOraInizio());
        assertEquals(prenotazioneSingola.getOraFine(), singolaCopia.getOraFine());
        assertFalse(singolaCopia.isOccorrenza());
        assertNull(singolaCopia.getIdSerie());
        assertNull(singolaCopia.getDataTermineSerie());

        // Verifica preservazione UUID e metadati della serie ricorrente
        assertEquals(prenotazioneSerie.getId(), serieCopia.getId());
        assertTrue(serieCopia.isOccorrenza());
        assertEquals("SERIE-001", serieCopia.getIdSerie());
        assertEquals(LocalDate.of(2027, 1, 18), serieCopia.getDataTermineSerie());

        // Verifica integrita del grafo: le prenotazioni copiate puntano alle copie, non agli originali
        assertSame(aulaCopia, singolaCopia.getAula());
        assertSame(docenteCopia, singolaCopia.getDocente());
        assertSame(aulaCopia, serieCopia.getAula());
        assertSame(docenteCopia, serieCopia.getDocente());
        assertNotSame(aula1, singolaCopia.getAula());
        assertNotSame(docente1, singolaCopia.getDocente());
    }

    @Test
    public void testCopiaProfondaArchivioVuoto() {
        DatiArchivio vuoto = new DatiArchivio(
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );
        DatiArchivio copia = vuoto.copiaProfonda();

        assertNotSame(vuoto, copia);
        assertTrue(copia.getAule().isEmpty());
        assertTrue(copia.getDocenti().isEmpty());
        assertTrue(copia.getPrenotazioni().isEmpty());
    }

    @Test
    public void testSerializzazioneConSubListNonSerializzabili() throws Exception {
        // subList() non e Serializable: il costruttore deve aver copiato in ArrayList (@post)
        DatiArchivio dati = new DatiArchivio(
                aule.subList(0, 1),
                docenti.subList(0, 1),
                prenotazioni.subList(0, 1)
        );

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(dati);
        }

        DatiArchivio ricaricato;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            ricaricato = (DatiArchivio) ois.readObject();
        }

        assertEquals(1, ricaricato.getAule().size());
        assertEquals("F1", ricaricato.getAule().get(0).getCodice());
        assertEquals(1, ricaricato.getDocenti().size());
        assertEquals(docente1.getId(), ricaricato.getDocenti().get(0).getId());
        assertEquals(1, ricaricato.getPrenotazioni().size());
        assertEquals(prenotazioneSingola.getId(), ricaricato.getPrenotazioni().get(0).getId());
    }
}