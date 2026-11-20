package fr.unicaen.cc.controller;

import java.util.ArrayList;
import java.util.List;

/**
 * Journal texte des actions de la partie.
 * Utilisé pour afficher dans une JTextArea (mode debug / observation).
 */
public class GameLogger {

    /** Lignes du journal. */
    private final List<String> lines = new ArrayList<>();

    /** Callback appelé à chaque nouvelle ligne (pour rafraîchir la vue). */
    private Runnable onNewLine;

    /**
     * Ajoute une ligne au journal.
     * @param msg le message à ajouter
     */
    public void log(String msg) {
        lines.add(msg);
        if (onNewLine != null) onNewLine.run();
    }

    /**
     * Ajoute un marqueur visuel de début de tour.
     * @param turn le numéro de tour
     */
    public void startTurn(int turn) {
        log("");
        log("========== TOUR " + turn + " ==========");
    }

    /**
     * Ajoute un marqueur visuel de fin de tour.
     * @param turn le numéro de tour
     */
    public void endTurn(int turn) {
        log("---------- FIN TOUR " + turn + " ----------");
    }

    /**
     * Retourne le contenu complet du journal sous forme de texte.
     * @return le journal concaténé
     */
    public String getText() {
        return String.join("\n", lines);
    }

    /**
     * Vide le journal.
     */
    public void clear() {
        lines.clear();
        if (onNewLine != null) onNewLine.run();
    }

    /**
     * Enregistre un callback déclenché à chaque nouvelle ligne.
     * @param r le callback
     */
    public void setOnNewLine(Runnable r) { this.onNewLine = r; }

    /**
     * Retourne la liste des lignes du journal.
     * @return la liste des lignes
     */
    public List<String> getLines() { return lines; }
}