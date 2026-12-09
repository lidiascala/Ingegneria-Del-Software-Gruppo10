package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari JUnit 5 per la classe {@link PersistenzaSuFile}.
 */
public class PersistenzaSuFileTest {

    @TempDir
    Path tempDir;

    private DatiArchivio creaDatiDiProva() {
        Aula aula = new Aula("F1", "Aula Magna", "Edificio F2", 0, 120);
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        Prenotazione singola = new Prenotazione(
                aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                80, LocalDate.of(2026, 12, 20), LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        Prenotazione ricorrente = new Prenotazione(
                aula, docente, TipoAttivita.SEMINARIO, "Seminario Testing",
                40, LocalDate.of(2026, 12, 21), LocalTime.of(15, 0), LocalTime.of(17, 0)
        );
        ricorrente.setSerie("SERIE-TEST", LocalDate.of(2027, 1, 18));

        return new DatiArchivio(
                Collections.singletonList(aula),
                Collections.singletonList(docente),
                Arrays.asList(singola, ricorrente)
        );
    }

    @Test
    public void testCostruttoreRifiutaPercorsoNonValido() {
        assertThrows(RuntimeException.class, () -> new PersistenzaSuFile(null));
        assertThrows(RuntimeException.class, () -> new PersistenzaSuFile(""));
        assertThrows(RuntimeException.class, () -> new PersistenzaSuFile("   "));
    }

    @Test
    public void testEsisteRestituisceFalseSeFileNonEsisteOEDirectory() {
        Path fileInesistente = tempDir.resolve("archivio.dat");
        PersistenzaSuFile pInesistente = new PersistenzaSuFile(fileInesistente.toString());
        assertFalse(pInesistente.esiste());

        PersistenzaSuFile pDirectory = new PersistenzaSuFile(tempDir.toString());
        assertFalse(pDirectory.esiste());
    }

    @Test
    public void testSalvaECaricaRoundTripCompleto() throws Exception {
        Path file = tempDir.resolve("archivio.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(file.toString());
        DatiArchivio originali = creaDatiDiProva();

        persistenza.salva(originali);
        assertTrue(persistenza.esiste());

        DatiArchivio ricaricati = persistenza.carica();

        assertEquals(1, ricaricati.getAule().size());
        assertEquals("F1", ricaricati.getAule().get(0).getCodice());
        assertEquals("Aula Magna", ricaricati.getAule().get(0).getNome());
        assertEquals(120, ricaricati.getAule().get(0).getCapienza());

        assertEquals(1, ricaricati.getDocenti().size());
        assertEquals(originali.getDocenti().get(0).getId(), ricaricati.getDocenti().get(0).getId());
        assertEquals("m.rossi@unisa.it", ricaricati.getDocenti().get(0).getEmail());

        assertEquals(2, ricaricati.getPrenotazioni().size());
        Prenotazione p1 = ricaricati.getPrenotazioni().get(0);
        Prenotazione p2 = ricaricati.getPrenotazioni().get(1);

        assertEquals(originali.getPrenotazioni().get(0).getId(), p1.getId());
        assertFalse(p1.isOccorrenza());

        assertEquals(originali.getPrenotazioni().get(1).getId(), p2.getId());
        assertTrue(p2.isOccorrenza());
        assertEquals("SERIE-TEST", p2.getIdSerie());
        assertEquals(LocalDate.of(2027, 1, 18), p2.getDataTermineSerie());
    }

    @Test
    public void testSalvaECaricaArchivioVuoto() throws Exception {
        Path file = tempDir.resolve("vuoto.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(file.toString());
        DatiArchivio vuoto = new DatiArchivio(
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );

        persistenza.salva(vuoto);
        DatiArchivio ricaricato = persistenza.carica();

        assertTrue(ricaricato.getAule().isEmpty());
        assertTrue(ricaricato.getDocenti().isEmpty());
        assertTrue(ricaricato.getPrenotazioni().isEmpty());
    }

    @Test
    public void testSalvaCreaDirectoryPadreSeMancante() throws Exception {
        Path fileAnnidato = tempDir.resolve("dati").resolve("gruppo10").resolve("archivio.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(fileAnnidato.toString());

        persistenza.salva(new DatiArchivio(
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        ));

        assertTrue(Files.exists(fileAnnidato));
        assertTrue(persistenza.esiste());
    }

    @Test
    public void testSovrascritturaAggiornaDatiSenzaLasciareFileTemporanei() throws Exception {
        Path file = tempDir.resolve("archivio.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(file.toString());

        Aula a1 = new Aula("A1", "Aula 1", "F2", 0, 50);
        Aula a2 = new Aula("A2", "Aula 2", "F2", 1, 80);

        persistenza.salva(new DatiArchivio(
                Collections.singletonList(a1),
                Collections.emptyList(),
                Collections.emptyList()
        ));
        persistenza.salva(new DatiArchivio(
                Arrays.asList(a1, a2),
                Collections.emptyList(),
                Collections.emptyList()
        ));

        DatiArchivio ricaricato = persistenza.carica();
        assertEquals(2, ricaricato.getAule().size());

        List<Path> fileInCartella;
        try (Stream<Path> s = Files.list(tempDir)) {
            fileInCartella = s.collect(Collectors.toList());
        }
        assertEquals(1, fileInCartella.size());
        assertEquals(file, fileInCartella.get(0));
    }

    @Test
    public void testSalvaRifiutaDatiNulliEDirectoryComeDestinazione() {
        Path file = tempDir.resolve("archivio.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(file.toString());
        assertThrows(RuntimeException.class, () -> persistenza.salva(null));

        PersistenzaSuFile suDirectory = new PersistenzaSuFile(tempDir.toString());
        DatiArchivio vuoto = new DatiArchivio(
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>()
        );
        assertThrows(PersistenzaException.class, () -> suDirectory.salva(vuoto));
    }

    @Test
    public void testCaricaFileInesistenteLanciaPersistenzaExceptionNonDanneggiato() {
        Path file = tempDir.resolve("non_esiste.dat");
        PersistenzaSuFile persistenza = new PersistenzaSuFile(file.toString());

        PersistenzaException ex = assertThrows(PersistenzaException.class, persistenza::carica);
        assertFalse(ex instanceof ArchivioDanneggiatoException);
    }

    @Test
    public void testCaricaFileCorrottoOVuotoLanciaArchivioDanneggiatoSenzaAlterareFile() throws Exception {
        Path fileCorrotto = tempDir.resolve("corrotto.dat");
        byte[] contenutoOriginale = "contenuto non serializzato e corrotto".getBytes(StandardCharsets.UTF_8);
        Files.write(fileCorrotto, contenutoOriginale);

        PersistenzaSuFile pCorrotto = new PersistenzaSuFile(fileCorrotto.toString());
        assertThrows(ArchivioDanneggiatoException.class, pCorrotto::carica);
        assertArrayEquals(contenutoOriginale, Files.readAllBytes(fileCorrotto));

        Path fileVuoto = tempDir.resolve("vuoto_corrotto.dat");
        Files.createFile(fileVuoto);
        PersistenzaSuFile pVuoto = new PersistenzaSuFile(fileVuoto.toString());
        assertThrows(ArchivioDanneggiatoException.class, pVuoto::carica);
    }

    @Test
    public void testCaricaTipoErratoONullSerializzatoLanciaArchivioDanneggiato() throws Exception {
        Path fileTipoErrato = tempDir.resolve("tipo_errato.dat");
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(fileTipoErrato))) {
            oos.writeObject("non sono un DatiArchivio");
        }
        PersistenzaSuFile pTipoErrato = new PersistenzaSuFile(fileTipoErrato.toString());
        assertThrows(ArchivioDanneggiatoException.class, pTipoErrato::carica);

        Path fileNull = tempDir.resolve("null_serializzato.dat");
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(fileNull))) {
            oos.writeObject(null);
        }
        PersistenzaSuFile pNull = new PersistenzaSuFile(fileNull.toString());
        assertThrows(ArchivioDanneggiatoException.class, pNull::carica);
    }

    @Test
    public void testConservaCopiaDanneggiataCreaBackupIdenticoNellaStessaDirectory() throws Exception {
        Path fileCorrotto = tempDir.resolve("archivio.dat");
        byte[] byteCorrotti = "dati corrotti da preservare".getBytes(StandardCharsets.UTF_8);
        Files.write(fileCorrotto, byteCorrotti);

        PersistenzaSuFile persistenza = new PersistenzaSuFile(fileCorrotto.toString());
        persistenza.conservaCopiaDanneggiata();

        List<Path> fileInCartella;
        try (Stream<Path> s = Files.list(tempDir)) {
            fileInCartella = s.collect(Collectors.toList());
        }

        assertEquals(2, fileInCartella.size());
        Path backup = fileInCartella.stream()
                .filter(p -> !p.equals(fileCorrotto))
                .findFirst()
                .orElse(null);

        assertNotNull(backup);
        assertTrue(backup.getFileName().toString().startsWith("archivio.dat"));
        assertArrayEquals(byteCorrotti, Files.readAllBytes(backup));
        assertArrayEquals(byteCorrotti, Files.readAllBytes(fileCorrotto));
    }
}