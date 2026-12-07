/**
 * @file Aula.java
 * @brief Entita di dominio che rappresenta un'aula universitaria.
 * @author Lidia Scala
 */
package it.unisa.diem.softeng.gruppo10.prenotazioneaule.model;

import java.io.Serializable;

/**
 * @class Aula
 * @brief Rappresenta un'aula del dipartimento universitario con i suoi dati identificativi e strutturali.
 *
 * Ogni aula e identificata univocamente dal proprio codice alfanumerico (`ED1.1`)
 * ed e ordinabile alfabeticamente per codice ignorando la distinzione tra maiuscole e minuscole (`FI4`).
 * Implementa `Serializable` per consentire la persistenza binaria dell'archivio (`ED4`).
 *
 * @invariant `codice != null && !codice.trim().isEmpty()`
 * @invariant `nome != null && !nome.trim().isEmpty()`
 * @invariant `edificio != null && !edificio.trim().isEmpty()`
 * @invariant `capienza >= 1`
 */
public class Aula implements Comparable<Aula>, Serializable {

    private static final long serialVersionUID = 1L;

    private String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    /**
     * @brief Costruisce una nuova istanza di `Aula`.
     *
     * @param[in] codice Codice identificativo univoco dell'aula (`ED1.1`).
     * @param[in] nome Denominazione leggibile dell'aula (`ED1.2`).
     * @param[in] edificio Edificio o plesso di appartenenza (`ED1.3`).
     * @param[in] piano Piano dell'edificio (`0` per piano terra, negativo per interrati, `ED1.4`).
     * @param[in] capienza Numero massimo di posti disponibili (`ED1.5`).
     *
     * @pre `codice`, `nome` ed `edificio` non nulli e non vuoti; `capienza >= 1`.
     * @post L'oggetto `Aula` e inizializzato con i valori specificati.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il codice identificativo univoco dell'aula.
     *
     * @return Il codice identificativo dell'aula.
     */
    public String getCodice() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il nome dell'aula.
     *
     * @return Il nome dell'aula.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     *
     * @return La denominazione dell'edificio.
     */
    public String getEdificio() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     *
     * @return Il numero del piano (`0` = piano terra, `< 0` = piano interrato).
     */
    public int getPiano() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     *
     * @return Il numero di posti disponibili (`>= 1`).
     */
    public int getCapienza() {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna il nome dell'aula (accesso package-private riservato a `GestoreAule`).
     *
     * @param[in] nome Nuovo nome dell'aula.
     * @pre `nome != null && !nome.trim().isEmpty()`
     * @post Il nome dell'aula e aggiornato al nuovo valore.
     */
    void setNome(String nome) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna l'edificio dell'aula (accesso package-private riservato a `GestoreAule`).
     *
     * @param[in] edificio Nuova denominazione dell'edificio.
     * @pre `edificio != null && !edificio.trim().isEmpty()`
     * @post L'edificio dell'aula e aggiornato al nuovo valore.
     */
    void setEdificio(String edificio) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna il piano dell'aula (accesso package-private riservato a `GestoreAule`).
     *
     * @param[in] piano Nuovo numero di piano.
     * @post Il piano dell'aula e aggiornato al nuovo valore.
     */
    void setPiano(int piano) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Aggiorna la capienza dell'aula (accesso package-private riservato a `GestoreAule`).
     *
     * @param[in] capienza Nuova capienza in numero di posti.
     * @pre `capienza >= 1`
     * @post La capienza dell'aula e aggiornata al nuovo valore.
     */
    void setCapienza(int capienza) {
        throw new UnsupportedOperationException("Da implementare");
    }

    /**
     * @brief Confronta due aule in ordine alfabetico crescente sul codice identificativo.
     *
     * Il confronto e case-insensitive in conformita al requisito `FI4`.
     *
     * @param[in] altra Altra aula da confrontare.
     * @return Valore negativo, zero o positivo se il codice precede, coincide o segue quello di `altra`.
     * @pre `altra != null`
     */
    @Override
    public int compareTo(Aula altra) {
        throw new UnsupportedOperationException("Da implementare");
    }
}
