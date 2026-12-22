package dao;

public class EtatAvancement {
    private int idEtat;
    private String libelle;

    public EtatAvancement() {
    }

    public EtatAvancement(int idEtat, String libelle) {
        this.idEtat = idEtat;
        this.libelle = libelle;
    }

    public int getIdEtat() { return idEtat; }
    public void setIdEtat(int idEtat) { this.idEtat = idEtat; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    @Override
    public String toString() {
        return libelle;
    }
        @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EtatAvancement)) return false;
        return idEtat == ((EtatAvancement) o).idEtat;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idEtat);
    }
}