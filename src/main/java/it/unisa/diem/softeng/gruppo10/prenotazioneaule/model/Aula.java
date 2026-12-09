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
 * La validazione dei dati (`ED1`) e responsabilita di `GestoreAule`, che lancia
 * `DatiNonValidiException`; costruttore e setter assumono rispettate le precondizioni.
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
        this.codice=codice;
        this.nome=nome;
        this.edificio=edificio;
        this.piano=piano;
        this.capienza=capienza;
    }

    /**
     * @brief Restituisce il codice identificativo univoco dell'aula.
     *
     * @return Il codice identificativo dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     *
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     *
     * @return La denominazione dell'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     *
     * @return Il numero del piano (`0` = piano terra, `< 0` = piano interrato).
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     *
     * @return Il numero di posti disponibili (`>= 1`).
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Aggiorna il nome dell'aula (accesso package-private riservato a `GestoreAule`).
     *
     * @param[in] nome Nuovo nome dell'aula.
     * @pre `nome != null && !nome.trim().isEmpty()`
     * @post Il nome dell'aula e aggiornato al nuovo valore.
     */
    void setNome(String nome) {
        this.nome=nome;
    }

    /**
     * @brief Aggiorna l'edificio dell'aula (accesso package-private riservato a `GestoreAule`).
     *
     * @param[in] edificio Nuova denominazione dell'edificio.
     * @pre `edificio != null && !edificio.trim().isEmpty()`
     * @post L'edificio dell'aula e aggiornato al nuovo valore.
     */
    void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Aggiorna il piano dell'aula (accesso package-private riservato a `GestoreAule`).
     *
     * @param[in] piano Nuovo numero di piano.
     * @post Il piano dell'aula e aggiornato al nuovo valore.
     */
    void setPiano(int piano) {
        this.piano=piano;
    }

    /**
     * @brief Aggiorna la capienza dell'aula (accesso package-private riservato a `GestoreAule`).
     *
     * @param[in] capienza Nuova capienza in numero di posti.
     * @pre `capienza >= 1`
     * @post La capienza dell'aula e aggiornata al nuovo valore.
     */
    void setCapienza(int capienza) {
        this.capienza=capienza;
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
        return codice.compareToIgnoreCase(altra.getCodice());
        /*if(codice.compareToIgnoreCase(altra.getCodice())==0)
            return nome.compareToIgnoreCase(altra.getNome());
          else
            return codice.compareToIgnoreCase(altra.getCodice());
        */
    }
}
