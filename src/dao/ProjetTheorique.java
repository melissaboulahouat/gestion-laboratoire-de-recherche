package dao;

import java.time.LocalDate;

public class ProjetTheorique extends ProjetRecherche {
    private String domaineTheorique;
    private String methodeAnalyse;

    public ProjetTheorique() {
    }

    public ProjetTheorique(int idProjet, String titre, String description,
                           LocalDate dateDebut, int dureeMois, LocalDate dateFin,
                           String encadreur, EtatAvancement etat,
                           String domaineTheorique, String methodeAnalyse) {
        super(idProjet, titre, description, dateDebut, dureeMois, dateFin, encadreur, etat);
        this.domaineTheorique = domaineTheorique;
        this.methodeAnalyse = methodeAnalyse;
    }

    public String getDomaineTheorique() { return domaineTheorique; }
    public void setDomaineTheorique(String domaineTheorique) { this.domaineTheorique = domaineTheorique; }

    public String getMethodeAnalyse() { return methodeAnalyse; }
    public void setMethodeAnalyse(String methodeAnalyse) { this.methodeAnalyse = methodeAnalyse; }

    @Override
    public String getType() {
        return "Théorique";
    }
}