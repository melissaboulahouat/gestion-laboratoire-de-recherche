package dao;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public abstract class ProjetRecherche {

    //  constantes (réglables) 
    public static final String[] PRIORITES = {"Basse", "Normale", "Haute"};
    public static final double SEUIL_ALERTE = 0.15;    // alerte quand il reste moins de 15 % de la durée
    public static final int ECART_A_SURVEILLER = 10;   // écart (en points) à partir duquel on surveille
    public static final int ECART_RETARD_RYTHME = 25;  // écart à partir duquel on est en retard sur le rythme

    private int idProjet;
    private String titre;
    private String description;
    private LocalDate dateDebut;
    private int dureeMois;          // durée prévue en mois
    private LocalDate dateFin;      // date réelle, peut être null
    private String encadreur;
    private String chercheur = "";   // valeur par défaut, comme priorite et avancement
    private EtatAvancement etat;
    private String priorite = "Normale";   //  valeur par défaut
    private int avancement = 0;            // pourcentage de 0 à 100

    public ProjetRecherche() {
    }

    public ProjetRecherche(int idProjet, String titre, String description,
                           LocalDate dateDebut, int dureeMois, LocalDate dateFin,
                           String encadreur, EtatAvancement etat) {
        this.idProjet = idProjet;
        this.titre = titre;
        this.description = description;
        this.dateDebut = dateDebut;
        this.dureeMois = dureeMois;
        this.dateFin = dateFin;
        this.encadreur = encadreur;
        this.etat = etat;
    }

    public int getIdProjet() { return idProjet; }
    public void setIdProjet(int idProjet) { this.idProjet = idProjet; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public int getDureeMois() { return dureeMois; }
    public void setDureeMois(int dureeMois) { this.dureeMois = dureeMois; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public String getEncadreur() { return encadreur; }
    public void setEncadreur(String encadreur) { this.encadreur = encadreur; }
    public String getChercheur() { return chercheur; }
    public void setChercheur(String chercheur) { this.chercheur = chercheur; }

    public EtatAvancement getEtat() { return etat; }
    public void setEtat(EtatAvancement etat) { this.etat = etat; }

    public String getPriorite() { return priorite; }
    public void setPriorite(String priorite) { this.priorite = priorite; }

    public int getAvancement() { return avancement; }
    public void setAvancement(int avancement) { this.avancement = avancement; }

    // Valeur calculée : dateDebut + dureeMois
    public LocalDate getDateFinPrevue() {
        if (dateDebut == null) {
            return null;
        }
        return dateDebut.plusMonths(dureeMois);
    }

    // Valeur calculée : retard en jours (0 si pas de retard)
    public long getTempsDepasse() {
        LocalDate prevue = getDateFinPrevue();
        if (prevue == null) {
            return 0;
        }
        LocalDate reference = (dateFin != null) ? dateFin : LocalDate.now();
        if (reference.isAfter(prevue)) {
            return ChronoUnit.DAYS.between(prevue, reference);
        }
        return 0;
    }

    // Vrai si le projet a dépassé sa date de fin prévue
    public boolean estEnRetard() {
        return getTempsDepasse() > 0;
    }

    // ===== NOUVEAU : méthodes calculées (aucune colonne en base) =====

    public boolean estTermine() {
        return etat != null && "Terminé".equalsIgnoreCase(etat.getLibelle());
    }

    // Un projet actif n'est ni terminé ni suspendu
    private boolean estActif() {
        return etat != null
                && !"Terminé".equalsIgnoreCase(etat.getLibelle())
                && !"Suspendu".equalsIgnoreCase(etat.getLibelle());
    }

    // Jours entre aujourd'hui et la fin prévue (négatif si la date est dépassée)
    public long getJoursRestants() {
        LocalDate prevue = getDateFinPrevue();
        if (prevue == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), prevue);
    }

    // Part de la durée prévue déjà écoulée, entre 0 et 100
    public int getPourcentageTempsEcoule() {
        LocalDate prevue = getDateFinPrevue();
        if (dateDebut == null || prevue == null) {
            return 0;
        }
        long total = ChronoUnit.DAYS.between(dateDebut, prevue);
        if (total <= 0) {
            return 100;
        }
        long ecoule = ChronoUnit.DAYS.between(dateDebut, LocalDate.now());
        long pourcentage = ecoule * 100 / total;
        return (int) Math.max(0, Math.min(100, pourcentage));
    }

    // Alerte discrète : il reste moins de 15 % de la durée et le projet n'est pas encore en retard
    public boolean estProcheEcheance() {
        if (!estActif() || estEnRetard()) {
            return false;
        }
        LocalDate prevue = getDateFinPrevue();
        if (dateDebut == null || prevue == null) {
            return false;
        }
        long total = ChronoUnit.DAYS.between(dateDebut, prevue);
        return getJoursRestants() <= total * SEUIL_ALERTE;
    }

    // Texte de la colonne « Échéance » (modifie les mots comme tu veux)
    public String getEcheanceTexte() {
        if (estTermine()) {
                        LocalDate prevue = getDateFinPrevue();
            if (dateFin == null || prevue == null) {
                return "Terminé";
            }
            long ecart = ChronoUnit.DAYS.between(prevue, dateFin);
            if (ecart > 0) {
                return "Terminé, retard de " + ecart + " j";
            }
            if (ecart < 0) {
                return "Terminé, " + (-ecart) + " j d'avance";
            }
            return "Terminé à temps";
        }
        if (estEnRetard()) {
            return "Retard de " + getTempsDepasse() + " j";
        }
        long jours = getJoursRestants();
        return jours == 0 ? "Aujourd'hui" : "Dans " + jours + " j";
    }

    // Compare le temps écoulé à l'avancement déclaré (modifie les mots comme tu veux)
    public String getRythme() {
        if (estTermine()) {
            return "Terminé";
        }
        if (!estActif()) {
            return "En pause";
        }
        if (estEnRetard()) {
            return "Échéance dépassée";
        }
        int ecart = getPourcentageTempsEcoule() - avancement;
        if (ecart <= ECART_A_SURVEILLER) {
            return "Dans les temps";
        }
        if (ecart <= ECART_RETARD_RYTHME) {
            return "À surveiller";
        }
        return "En retard sur le rythme";
    }

    public abstract String getType();
}