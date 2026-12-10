package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Verifica la gestione delle aule prevista dai requisiti FI1–FI5 ed ED1.
 *
 * Copre inserimento, modifica, rimozione, ordinamento, ricerca e ripristino
 * dell'elenco usato durante il caricamento dell'archivio.
 *
 * @author Emanuele Picariello
 */
public class GestoreAuleTest {

    private GestoreAule gestore;

    @BeforeEach
    public void preparaGestore() {
        gestore = new GestoreAule();
    }

    @Test
    public void nuovoGestoreHaElencoVuoto() {
        assertTrue(gestore.getElenco().isEmpty());
    }

    @Test
    public void trovaAulaInseritaIgnorandoMaiuscoleEMinuscole() throws Exception {
        Aula aula = new Aula("A101", "Aula Magna", "F2", 0, 100);

        gestore.inserisci(aula);

        assertSame(aula, gestore.trova("a101"));
        assertEquals(1, gestore.getElenco().size());
    }

    @Test
    public void inserisciRifiutaCodiceDuplicatoEConservaAulaOriginale() throws Exception {
        Aula originale = new Aula("A101", "Aula Magna", "F2", 0, 100);
        Aula duplicata = new Aula("a101", "Laboratorio", "F3", 1, 30);
        gestore.inserisci(originale);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.inserisci(duplicata));
        assertEquals("codice", errore.getCampo());

        assertSame(originale, gestore.trova("A101"));
        assertEquals(1, gestore.getElenco().size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "A-101", "A 101"})
    public void inserisciRifiutaCodiceVuotoONonAlfanumerico(String codice) {
        Aula aula = new Aula(codice, "Aula Magna", "F2", 0, 30);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.inserisci(aula));
        assertEquals("codice", errore.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }

    @Test
    public void inserisciRifiutaNomeVuoto() {
        Aula aula = new Aula("A101", "", "F2", 0, 30);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.inserisci(aula));
        assertEquals("nome", errore.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }

    @Test
    public void inserisciRifiutaEdificioVuoto() {
        Aula aula = new Aula("A101", "Aula Magna", "", 0, 30);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.inserisci(aula));
        assertEquals("edificio", errore.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    public void inserisciRifiutaCapienzaInferioreAUno(int capienza) {
        Aula aula = new Aula("A101", "Laboratorio", "F2", 0, capienza);

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class, () -> gestore.inserisci(aula));
        assertEquals("capienza", errore.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }

    @Test
    public void inserisciAccettaPianoInterratoECapienzaDiUnPosto() throws Exception {
        Aula aula = new Aula("L01", "Laboratorio", "F2", -1, 1);

        gestore.inserisci(aula);

        assertSame(aula, gestore.trova("L01"));
    }

    @Test
    public void trovaSegnalaCodiceInesistente() {
        assertThrows(ElementoNonTrovatoException.class, () -> gestore.trova("X999"));
    }

    @Test
    public void modificaAggiornaIDatiEConservaIlCodice() throws Exception {
        gestore.inserisci(new Aula("A101", "Aula Alfa", "F2", 0, 30));

        gestore.modifica("A101", "Laboratorio Reti", "F3", -1, 45);

        Aula modificata = gestore.trova("A101");
        assertAll(
                () -> assertEquals("A101", modificata.getCodice()),
                () -> assertEquals("Laboratorio Reti", modificata.getNome()),
                () -> assertEquals("F3", modificata.getEdificio()),
                () -> assertEquals(-1, modificata.getPiano()),
                () -> assertEquals(45, modificata.getCapienza()),
                () -> assertEquals(1, gestore.getElenco().size())
        );
    }

    @Test
    public void modificaConCapienzaNonValidaConservaTuttiIDati() throws Exception {
        gestore.inserisci(new Aula("A101", "Aula Alfa", "F2", 0, 30));

        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica("A101", "Nuovo nome", "F3", 2, 0));
        assertEquals("capienza", errore.getCampo());

        Aula aula = gestore.trova("A101");
        assertAll(
                () -> assertEquals("Aula Alfa", aula.getNome()),
                () -> assertEquals("F2", aula.getEdificio()),
                () -> assertEquals(0, aula.getPiano()),
                () -> assertEquals(30, aula.getCapienza())
        );
    }

    @Test
    public void modificaSegnalaCodiceInesistente() {
        assertThrows(ElementoNonTrovatoException.class,
                () -> gestore.modifica("X999", "Aula Alfa", "F2", 0, 30));
    }

    @Test
    public void rimuoviRestituisceAulaEliminataEConservaLeAltre() throws Exception {
        Aula prima = new Aula("A101", "Aula Alfa", "F2", 0, 30);
        Aula seconda = new Aula("B202", "Aula Beta", "F3", 1, 40);
        gestore.inserisci(prima);
        gestore.inserisci(seconda);

        Aula rimossa = gestore.rimuovi("A101");

        assertSame(prima, rimossa);
        assertEquals(Collections.singletonList(seconda), gestore.getElenco());
        assertThrows(ElementoNonTrovatoException.class,
                () -> gestore.trova("A101"));
    }

    @Test
    public void rimuoviSegnalaCodiceInesistente() {
        assertThrows(ElementoNonTrovatoException.class,
                () -> gestore.rimuovi("X999"));
    }

    @Test
    public void getElencoOrdinaLeAulePerCodiceCrescente() throws Exception {
        Aula prima = new Aula("A101", "Aula Zeta", "F2", 0, 30);
        Aula seconda = new Aula("B202", "Aula Alfa", "F2", 1, 40);
        gestore.inserisci(seconda);
        gestore.inserisci(prima);

        assertEquals(Arrays.asList(prima, seconda), gestore.getElenco());
    }

    @Test
    public void cercaPerNomeTrovaLaSottostringaEOrdinaPerCodice() throws Exception {
        Aula prima = new Aula("A101", "Laboratorio Reti", "F2", 0, 30);
        Aula seconda = new Aula("B202", "Laboratorio Sistemi", "F2", 1, 40);
        Aula esclusa = new Aula("C303", "Aula Magna", "F3", 0, 100);
        gestore.inserisci(seconda);
        gestore.inserisci(esclusa);
        gestore.inserisci(prima);

        assertEquals(Arrays.asList(prima, seconda), gestore.cercaPerNome("BORAT"));
        assertTrue(gestore.cercaPerNome("biblioteca").isEmpty());
    }

    @Test
    public void cercaPerCodiceRichiedeUnaCorrispondenzaCompleta() throws Exception {
        Aula aula = new Aula("A101", "Aula Alfa", "F2", 0, 30);
        gestore.inserisci(aula);

        assertEquals(Collections.singletonList(aula), gestore.cercaPerCodice("a101"));
        assertTrue(gestore.cercaPerCodice("A10").isEmpty());
        assertTrue(gestore.cercaPerCodice("X999").isEmpty());
    }

    @Test
    public void cercaPerCapienzaMinimaIncludeLaSogliaEOrdinaPerCodice() throws Exception {
        Aula sottoSoglia = new Aula("C303", "Aula Gamma", "F2", 0, 29);
        Aula sullaSoglia = new Aula("B202", "Aula Beta", "F2", 0, 30);
        Aula sopraSoglia = new Aula("A101", "Aula Alfa", "F2", 0, 31);
        gestore.inserisci(sottoSoglia);
        gestore.inserisci(sullaSoglia);
        gestore.inserisci(sopraSoglia);

        assertEquals(Arrays.asList(sopraSoglia, sullaSoglia),
                gestore.cercaPerCapienzaMinima(30));
        assertTrue(gestore.cercaPerCapienzaMinima(32).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    public void cercaPerCapienzaMinimaRifiutaSoglieInferioriAUno(int soglia) {
        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.cercaPerCapienzaMinima(soglia));
        assertEquals("capienza", errore.getCampo());
    }

    @Test
    public void ripristinaSostituisceLeAulePrecedenti() throws Exception {
        Aula precedente = new Aula("A101", "Aula Alfa", "F2", 0, 30);
        Aula recuperata = new Aula("B202", "Aula Beta", "F3", 1, 40);
        gestore.inserisci(precedente);

        gestore.ripristina(Collections.singletonList(recuperata));

        assertEquals(Collections.singletonList(recuperata), gestore.getElenco());
        assertThrows(ElementoNonTrovatoException.class,
                () -> gestore.trova("A101"));
    }

    @Test
    public void inserimentoOggettoNulloSegnalaUnErroreGenerale() {
        DatiNonValidiException errore = assertThrows(DatiNonValidiException.class,
                () -> gestore.inserisci(null));

        assertEquals("", errore.getCampo());
        assertTrue(gestore.getElenco().isEmpty());
    }
}
