/**
 * @file IntegrazioneArchivioTest.java
 * @brief Test di integrazione end-to-end del package model senza GUI.
 * @author Manuel Sabato
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class IntegrazioneArchivioTest {

    private static final Clock OROLOGIO_FISSO =
            Clock.fixed(Instant.parse("2026-12-10T09:00:00Z"), ZoneId.of("UTC"));

    @TempDir
    Path tempDir;

    private Archivio creaArchivioSuDisco(Path fileArchivio, Configurazione configurazione) {
        return new Archivio(new PersistenzaSuFile(fileArchivio.toString()), configurazione, OROLOGIO_FISSO);
    }

    @Test
    public void primoAvvioCreaArchivioVuotoEPersisteDopoSalvataggio() throws Exception {
        Path fileArchivio = tempDir.resolve("archivio.dat");
        Archivio primoAvvio = creaArchivioSuDisco(fileArchivio, Configurazione.predefinita());

        primoAvvio.carica();
        assertTrue(primoAvvio.getAule().getElenco().isEmpty());
        assertFalse(Files.exists(fileArchivio));

        Aula aula = new Aula("F1", "Aula F1", "Edificio F", 0, 80);
        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Prenotazione prenotazione = new Prenotazione(aula, docente, TipoAttivita.LEZIONE,
                "Ingegneria del Software", 45, LocalDate.of(2026, 12, 15),
                LocalTime.of(9, 0), LocalTime.of(11, 0));

        primoAvvio.inserisciAula(aula);
        primoAvvio.inserisciDocente(docente);
        primoAvvio.inserisciPrenotazione(prenotazione);
        assertTrue(Files.exists(fileArchivio));

        Archivio secondoAvvio = creaArchivioSuDisco(fileArchivio, Configurazione.predefinita());
        secondoAvvio.carica();

        assertEquals(1, secondoAvvio.getAule().getElenco().size());
        assertEquals("F1", secondoAvvio.getAule().getElenco().get(0).getCodice());
        assertEquals(1, secondoAvvio.getDocenti().getElenco().size());
        assertEquals(docente.getId(), secondoAvvio.getDocenti().getElenco().get(0).getId());
        assertEquals(1, secondoAvvio.getPrenotazioni().getElenco().size());
        assertEquals(prenotazione.getId(), secondoAvvio.getPrenotazioni().getElenco().get(0).getId());
    }

    @Test
    public void riavvioConservaCollegamentoDocentePrenotazioneDopoModificaEmail() throws Exception {
        Path fileArchivio = tempDir.resolve("archivio.dat");
        Archivio primo = creaArchivioSuDisco(fileArchivio, Configurazione.predefinita());
        primo.carica();

        Aula aula = new Aula("F1", "Aula F1", "Edificio F", 0, 60);
        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        UUID idDocente = docente.getId();
        Prenotazione p = new Prenotazione(aula, docente, TipoAttivita.ESAME, "Programmazione",
                30, LocalDate.of(2026, 12, 16), LocalTime.of(14, 0), LocalTime.of(16, 0));
        primo.inserisciAula(aula);
        primo.inserisciDocente(docente);
        primo.inserisciPrenotazione(p);

        Archivio secondo = creaArchivioSuDisco(fileArchivio, Configurazione.predefinita());
        secondo.carica();
        secondo.modificaDocente("mario.rossi@unisa.it", "Mario", "Rossi", "m.rossi@unisa.it");

        Archivio terzo = creaArchivioSuDisco(fileArchivio, Configurazione.predefinita());
        terzo.carica();

        Docente riletto = terzo.getDocenti().trova("m.rossi@unisa.it");
        assertEquals(idDocente, riletto.getId());
        Prenotazione prenotazioneRiletta = terzo.getPrenotazioni().getElenco().get(0);
        assertEquals(idDocente, prenotazioneRiletta.getDocente().getId());
        assertEquals("m.rossi@unisa.it", prenotazioneRiletta.getDocente().getEmail());
    }

    @Test
    public void configurazioneEsternaValidaOFallbackConAvvisi() throws Exception {
        Path fileConfig = tempDir.resolve("config.properties");
        Files.write(fileConfig,
                "orario.minimo=09:00\norario.massimo=18:00\ndomini.ammessi=unisa.it,studenti.unisa.it\n"
                        .getBytes(StandardCharsets.UTF_8));

        LettoreConfigurazione lettoreValido = new LettoreConfigurazione();
        Configurazione config = lettoreValido.leggi(fileConfig.toString());
        assertTrue(lettoreValido.getAvvisi().isEmpty());

        Archivio archivio = creaArchivioSuDisco(tempDir.resolve("archivio.dat"), config);
        archivio.carica();
        Aula aula = new Aula("F1", "Aula F1", "Edificio F", 0, 50);
        Docente studenteDoc = new Docente("luca.verdi@studenti.unisa.it", "Luca", "Verdi");
        archivio.inserisciAula(aula);
        archivio.inserisciDocente(studenteDoc);

        Prenotazione fuoriFascia = new Prenotazione(aula, studenteDoc, TipoAttivita.LEZIONE, "Analisi",
                20, LocalDate.of(2026, 12, 15), LocalTime.of(8, 0), LocalTime.of(9, 0));
        assertThrows(DatiNonValidiException.class, () -> archivio.inserisciPrenotazione(fuoriFascia));

        LettoreConfigurazione lettoreMancante = new LettoreConfigurazione();
        Configurazione daMancante = lettoreMancante.leggi(tempDir.resolve("assente.properties").toString());
        assertFalse(lettoreMancante.getAvvisi().isEmpty());
        assertEquals(LocalTime.of(8, 0), daMancante.getOrarioMinimo());
        assertEquals(LocalTime.of(20, 0), daMancante.getOrarioMassimo());
        assertTrue(daMancante.isDominioAmmesso("mario@unisa.it"));

        Path fileInvalido = tempDir.resolve("invalido.properties");
        Files.write(fileInvalido,
                "orario.minimo=20:00\norario.massimo=08:00\ndomini.ammessi=\n"
                        .getBytes(StandardCharsets.UTF_8));

        LettoreConfigurazione lettoreInvalido = new LettoreConfigurazione();
        Configurazione daInvalido = lettoreInvalido.leggi(fileInvalido.toString());
        assertFalse(lettoreInvalido.getAvvisi().isEmpty());
        assertEquals(LocalTime.of(8, 0), daInvalido.getOrarioMinimo());
        assertEquals(LocalTime.of(20, 0), daInvalido.getOrarioMassimo());
        assertTrue(daInvalido.isDominioAmmesso("mario@unisa.it"));
    }

    @Test
    public void fileDanneggiatoConservatoIntattoEBackupCreatoAlPrimoSalvataggio() throws Exception {
        Path fileArchivio = tempDir.resolve("archivio.dat");
        byte[] byteCorrotti = "contenuto-binario-non-valido".getBytes(StandardCharsets.UTF_8);
        Files.write(fileArchivio, byteCorrotti);

        Archivio archivio = creaArchivioSuDisco(fileArchivio, Configurazione.predefinita());
        assertThrows(ArchivioDanneggiatoException.class, archivio::carica);
        assertArrayEquals(byteCorrotti, Files.readAllBytes(fileArchivio));
        try (Stream<Path> voci = Files.list(tempDir)) {
            assertEquals(1, voci.count());
        }

        archivio.proseguiDopoDanno();
        try (Stream<Path> voci = Files.list(tempDir)) {
            assertEquals(1, voci.count());
        }

        archivio.inserisciAula(new Aula("P1", "Aula P1", "Edificio F", 0, 50));

        List<Path> filePresenti;
        try (Stream<Path> voci = Files.list(tempDir)) {
            filePresenti = voci.collect(Collectors.toList());
        }
        assertEquals(2, filePresenti.size());
        Path backup = filePresenti.stream()
                .filter(p -> !p.getFileName().toString().equals("archivio.dat"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("File di backup atteso"));
        assertArrayEquals(byteCorrotti, Files.readAllBytes(backup));

        Archivio ricaricato = creaArchivioSuDisco(fileArchivio, Configurazione.predefinita());
        ricaricato.carica();
        assertEquals(1, ricaricato.getAule().getElenco().size());
        assertEquals("P1", ricaricato.getAule().getElenco().get(0).getCodice());
    }

    @Test
    public void cicloCompletoSerieConflittoAlternativaECancellazioneParziale() throws Exception {
        Path fileArchivio = tempDir.resolve("archivio.dat");
        Archivio archivio = creaArchivioSuDisco(fileArchivio, Configurazione.predefinita());
        archivio.carica();

        Aula p1 = new Aula("P1", "Aula P1", "Edificio F", 0, 50);
        Aula p2 = new Aula("P2", "Aula P2", "Edificio F", 1, 60);
        Docente rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente bianchi = new Docente("anna.bianchi@unisa.it", "Anna", "Bianchi");
        archivio.inserisciAula(p1);
        archivio.inserisciAula(p2);
        archivio.inserisciDocente(rossi);
        archivio.inserisciDocente(bianchi);

        LocalDate inizioSerie = LocalDate.of(2026, 12, 15);
        LocalDate secondaData = inizioSerie.plusWeeks(1);
        archivio.inserisciPrenotazione(new Prenotazione(p1, bianchi, TipoAttivita.SEMINARIO, "Seminario",
                30, secondaData, LocalTime.of(9, 0), LocalTime.of(11, 0)));

        Prenotazione prima = new Prenotazione(p1, rossi, TipoAttivita.LEZIONE, "Fisica",
                35, inizioSerie, LocalTime.of(9, 0), LocalTime.of(11, 0));
        List<Prenotazione> occorrenze = archivio.getPrenotazioni().generaOccorrenze(prima, inizioSerie.plusWeeks(2));

        SovrapposizioneException ex = assertThrows(SovrapposizioneException.class,
                () -> archivio.inserisciSerie(occorrenze));
        Conflitto conflitto = ex.getConflitti().get(0);
        assertEquals(secondaData, conflitto.getData());

        List<Prenotazione> alternative = archivio.calcolaAlternative(occorrenze.get(1), conflitto, null);
        assertFalse(alternative.isEmpty());
        occorrenze.set(1, alternative.get(0));

        archivio.inserisciSerie(occorrenze);

        Archivio dopoSerie = creaArchivioSuDisco(fileArchivio, Configurazione.predefinita());
        dopoSerie.carica();
        assertEquals(4, dopoSerie.getPrenotazioni().getElenco().size());

        Prenotazione secondaDellaSerie = dopoSerie.getPrenotazioni().filtra(null, rossi).get(1);
        assertEquals(2, dopoSerie.cancellaOccorrenzaESuccessive(secondaDellaSerie));

        Archivio dopoCancellazione = creaArchivioSuDisco(fileArchivio, Configurazione.predefinita());
        dopoCancellazione.carica();
        assertEquals(2, dopoCancellazione.getPrenotazioni().getElenco().size());
        assertEquals(1, dopoCancellazione.getPrenotazioni().filtra(null, rossi).size());
    }
}
