
package dao;

import java.time.LocalDate;

public class ProjetExperimental extends ProjetRecherche {
    private String materielUtilise;
    private String laboratoireSalle;

    public ProjetExperimental() {
    }

    public ProjetExperimental(int idProjet, String titre, String description,
                              LocalDate dateDebut, int dureeMois, LocalDate dateFin,
                              String encadreur, EtatAvancement etat,
                              String materielUtilise, String laboratoireSalle) {
        super(idProjet, titre, description, dateDebut, dureeMois, dateFin, encadreur, etat);
        this.materielUtilise = materielUtilise;
        this.laboratoireSalle = laboratoireSalle;
    }

    public String getMaterielUtilise() { return materielUtilise; }
    public void setMaterielUtilise(String materielUtilise) { this.materielUtilise = materielUtilise; }

    public String getLaboratoireSalle() { return laboratoireSalle; }
    public void setLaboratoireSalle(String laboratoireSalle) { this.laboratoireSalle = laboratoireSalle; }

    @Override
    public String getType() {
        return "Expérimental";
    }
}