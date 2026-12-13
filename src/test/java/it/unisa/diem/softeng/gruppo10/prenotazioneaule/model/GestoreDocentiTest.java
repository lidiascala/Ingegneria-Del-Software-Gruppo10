package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica inserimento, modifica, rimozione, ordinamento, ricerca
 * e ripristino dell'anagrafica docenti (FI6–FI10, ED2).
 *
 * Verifica anche il trattamento dei docenti già presenti quando cambiano
 * i domini ammessi (FI27, ED5.2).
 *
 * @author Emanuele Picariello
 */
public class GestoreDocentiTest {

    private static final String EMAIL = "anna.rossi@unisa.it";
    private GestoreDocenti gestore;

    @BeforeEach
    public void preparaGestore() {
        gestore = new GestoreDocenti(Configurazione.predefinita());
    }

    @Test
    public void nuovoGestoreHaElencoVuoto() {
        assertTrue(gestore.getElenco().isEmpty());
    }

    @Test
    public void inserisceETrovaIlDocenteIgnorandoLeMaiuscole() throws Exception {
        Docente anna = new Docente(EMAIL, "Anna", "Rossi");
        gestore.inserisci(anna);

        assertSame(anna, gestore.trova("ANNA.ROSSI@UNISA.IT"));
        assertEquals(Collections.singletonList(anna), gestore.getElenco());
    }

    @Test
    public void usaIlDominioDellaConfigurazioneRicevuta() throws Exception {
        Configurazione configurazione = new Configurazione(
                LocalTime.of(8, 0), LocalTime.of(20, 0),
                Collections.singleton("dipartimento.example"));
        GestoreDocenti personalizzato = new GestoreDocenti(configurazione);
        Docente anna = new Docente("anna@DIPARTIMENTO.EXAMPLE", "Anna", "Rossi");

        personalizzato.inserisci(anna);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> personalizzato.inserisci(new Docente(EMAIL, "Eva", "Neri")));
        assertEquals("email", errore.getCampo());
        assertEquals(Collections.singletonList(anna), personalizzato.getElenco());
    }

    @ParameterizedTest
    @ValueSource(strings = {"senzaChiocciola", "@unisa.it", "anna@",
            "anna@@unisa.it", "an na@unisa.it", "anna@esterno.example"})
    public void rifiutaEmailMalformataODominioNonAmmesso(String email) {
        Docente docente = new Docente(email, "Anna", "Rossi");

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.inserisci(docente));
        assertEquals("email", errore.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }

    @Test
    public void inserimentoRifiutaNomeVuoto() {
        verificaInserimentoRifiutato("nome", "", "Rossi");
    }

    @Test
    public void inserimentoRifiutaCognomeVuoto() {
        verificaInserimentoRifiutato("cognome", "Anna", "");
    }

    private void verificaInserimentoRifiutato(String campoAtteso, String nome, String cognome) {
        Docente docente = new Docente(EMAIL, nome, cognome);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.inserisci(docente));
        assertEquals(campoAtteso, errore.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }

    @Test
    public void rifiutaEmailDuplicataEConservaIlDocenteOriginale() throws Exception {
        Docente originale = new Docente(EMAIL, "Anna", "Rossi");
        gestore.inserisci(originale);
        Docente duplicato = new Docente("ANNA.ROSSI@UNISA.IT", "Eva", "Neri");

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.inserisci(duplicato));
        assertEquals("email", errore.getCampo());
        assertSame(originale, gestore.trova(EMAIL));
        assertEquals(1, gestore.getElenco().size());
    }

    @Test
    public void modificaEmailENominativoConservandoIdentita() throws Exception {
        Docente docente = new Docente(EMAIL, "Anna", "Rossi");
        UUID idOriginale = docente.getId();
        gestore.inserisci(docente);

        String nuovaEmail = "anna.verdi@unisa.it";
        gestore.modifica(EMAIL, "Anna Maria", "Verdi", nuovaEmail);

        Docente aggiornato = gestore.trova(nuovaEmail);
        assertAll(
                () -> assertEquals(idOriginale, aggiornato.getId()),
                () -> assertEquals("Anna Maria", aggiornato.getNome()),
                () -> assertEquals("Verdi", aggiornato.getCognome()),
                () -> assertEquals(nuovaEmail, aggiornato.getEmail()),
                () -> assertThrows(ElementoNonTrovatoException.class,
                        () -> gestore.trova(EMAIL)),
                () -> assertEquals(1, gestore.getElenco().size()));
    }

    @Test
    public void modificaRifiutaDominioNonAmmesso() throws Exception {
        verificaModificaRifiutata("email", "Nuovo", "Cognome", "altro@esterno.example");
    }

    @Test
    public void modificaRifiutaEmailConDueChiocciole() throws Exception {
        verificaModificaRifiutata("email", "Nuovo", "Cognome", "errato@@unisa.it");
    }

    @Test
    public void modificaRifiutaEmailGiaAssegnataIgnorandoLeMaiuscole()
            throws Exception {
        verificaModificaRifiutata("email", "Nuovo", "Cognome", "EVA@UNISA.IT");
    }

    @Test
    public void modificaRifiutaNomeVuoto() throws Exception {
        verificaModificaRifiutata("nome", "", "Cognome", "nuova@unisa.it");
    }

    @Test
    public void modificaRifiutaCognomeVuoto() throws Exception {
        verificaModificaRifiutata("cognome", "Nuovo", "", "nuova@unisa.it");
    }

    private void verificaModificaRifiutata(String campoAtteso, String nome, String cognome,
            String nuovaEmail) throws Exception {
        Docente anna = new Docente(EMAIL, "Anna", "Rossi");
        Docente eva = new Docente("eva@unisa.it", "Eva", "Neri");
        gestore.inserisci(anna);
        gestore.inserisci(eva);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica(EMAIL, nome, cognome, nuovaEmail));
        assertEquals(campoAtteso, errore.getCampo());

        assertSame(anna, gestore.trova(EMAIL));
        assertSame(eva, gestore.trova("eva@unisa.it"));
        assertEquals("Anna", anna.getNome());
        assertEquals("Rossi", anna.getCognome());
        assertEquals(EMAIL, anna.getEmail());
        assertEquals(2, gestore.getElenco().size());
    }

    @Test
    public void modificaAnagraficaConDominioStoricoSeEmailInvariata()
            throws Exception {
        String storica = "anna@storico.example";
        Docente anna = new Docente(storica, "Anna", "Rossi");
        gestore.ripristina(Collections.singletonList(anna));

        gestore.modifica(storica, "Anna Maria", "Verdi", "ANNA@STORICO.EXAMPLE");

        Docente aggiornato = gestore.trova(storica);
        assertEquals(anna.getId(), aggiornato.getId());
        assertEquals("Anna Maria", aggiornato.getNome());
        assertEquals("Verdi", aggiornato.getCognome());
    }

    @Test
    public void segnalaDocenteInesistente() {
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.trova(EMAIL));
        assertThrows(ElementoNonTrovatoException.class,
                () -> gestore.modifica(EMAIL, "Anna", "Rossi", EMAIL));
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.rimuovi(EMAIL));
    }

    @Test
    public void rimuoveSoloIlDocenteRichiesto() throws Exception {
        Docente anna = new Docente(EMAIL, "Anna", "Rossi");
        Docente eva = new Docente("eva@unisa.it", "Eva", "Neri");
        gestore.inserisci(anna);
        gestore.inserisci(eva);

        assertSame(anna, gestore.rimuovi(EMAIL));
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.trova(EMAIL));
        assertEquals(Collections.singletonList(eva), gestore.getElenco());
    }

    @Test
    public void ordinaPerCognomePoiNomePoiEmailIgnorandoLeMaiuscole()
            throws Exception {
        Docente neri = new Docente("z@unisa.it", "Zoe", "neri");
        Docente annaA = new Docente("a@unisa.it", "anna", "Rossi");
        Docente annaB = new Docente("B@unisa.it", "Anna", "rossi");
        Docente luca = new Docente("l@unisa.it", "Luca", "Rossi");

        for (Docente docente : Arrays.asList(luca, annaB, annaA, neri)) {
            gestore.inserisci(docente);
        }

        assertEquals(Arrays.asList(neri, annaA, annaB, luca), gestore.getElenco());
        assertEquals(Arrays.asList(annaA, annaB, luca), gestore.cercaPerCognome("OSS"));
        assertTrue(gestore.cercaPerCognome("Bianchi").isEmpty());
    }

    /**
 * @brief Verifica la ricerca parziale e completa per e-mail,
 *        ignorando maiuscole e minuscole e rispettando
 *        l'ordinamento dei risultati (`FI9`, `FI10`).
 */
@Test
public void cercaPerEmailTrovaTutteLeCorrispondenzeInOrdine()
        throws Exception {

    Docente anna = new Docente(EMAIL, "Anna", "Rossi");
    Docente luca = new Docente(
            "luca.rossi@unisa.it", "Luca", "Rossi");

    gestore.inserisci(luca);
    gestore.inserisci(anna);

    assertEquals(Arrays.asList(anna, luca),
            gestore.cercaPerEmail("OSSİ@".replace('İ', 'I')));

    assertEquals(Collections.singletonList(anna),
            gestore.cercaPerEmail("anna.rossi"));

    assertEquals(Collections.singletonList(anna),
            gestore.cercaPerEmail("ANNA.ROSSI@UNISA.IT"));

    assertTrue(gestore.cercaPerEmail("assente").isEmpty());

    assertEquals(gestore.getElenco(),
            gestore.cercaPerEmail(""));
}

/**
 * @brief Verifica la ricerca parziale per nome,
 *        l'ordinamento per cognome e la gestione
 *        dei criteri vuoti (`FI9`, `FI10`).
 */
@Test
public void cercaPerNomeFiltraSoloIlNomeEOrdinaPerCognome()
        throws Exception {

    Docente mario = new Docente(
            "mario@unisa.it", "Mario", "Verdi");

    Docente maria = new Docente(
            "maria@unisa.it", "Maria", "Rossi");

    gestore.inserisci(mario);
    gestore.inserisci(maria);

    gestore.inserisci(new Docente(
            "luca.mari@unisa.it", "Luca", "Mari"));

    assertEquals(Arrays.asList(maria, mario),
            gestore.cercaPerNome("aRI"));

    assertTrue(gestore.cercaPerNome("Eva").isEmpty());

    assertEquals(gestore.getElenco(),
            gestore.cercaPerNome("  "));
}

    /**
     * @brief Verifica che l'identificazione del docente
     *        e il controllo dei duplicati utilizzino
     *        l'indirizzo e-mail completo (`ED2.1`).
     */
    @Test
    public void identificazioneEDuplicatiUsanoSoloEmailCompleta()
            throws Exception {

        Docente anna = new Docente(EMAIL, "Anna", "Rossi");

        Docente luca = new Docente(
                "rossi@unisa.it", "Luca", "Rossi");

        gestore.inserisci(anna);
        gestore.inserisci(luca);

        assertEquals(Arrays.asList(anna, luca),
                gestore.cercaPerEmail("rossi@unisa.it"));

        assertSame(luca, gestore.trova("ROSSI@UNISA.IT"));

        assertThrows(ElementoNonTrovatoException.class,
                () -> gestore.trova("rossi"));
    }

    @Test
    public void ripristinaSostituisceIContenutiPrecedenti() throws Exception {
        gestore.inserisci(new Docente(EMAIL, "Anna", "Rossi"));
        Docente recuperato = new Docente("eva@unisa.it", "Eva", "Neri");

        gestore.ripristina(Collections.singletonList(recuperato));

        assertEquals(Collections.singletonList(recuperato), gestore.getElenco());
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.trova(EMAIL));
    }

    @Test
    public void inserimentoOggettoNulloSegnalaUnErroreGenerale() {
        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci(null));

        assertEquals("", errore.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }
}
