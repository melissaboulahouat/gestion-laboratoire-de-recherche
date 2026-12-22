package service;

import dao.ProjetDAO;
import dao.ProjetExperimental;
import dao.ProjetRecherche;
import dao.ProjetTheorique;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import dao.EtatAvancement;
public class ProjetService {
    private ProjetDAO dao = new ProjetDAO();

    private void verifier(ProjetRecherche p) {
                if (p.getDateFin() != null && p.getDateFin().isAfter(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("La date de fin réelle ne peut pas être dans le futur.");
        }
                if (p.getChercheur() == null || p.getChercheur().trim().isEmpty()) {
            throw new IllegalArgumentException("Le chercheur est obligatoire.");
        }
        
        if (p.getTitre() == null || p.getTitre().trim().isEmpty()) {
            throw new IllegalArgumentException("Le titre est obligatoire.");
        }
        if (p.getDateDebut() == null) {
            throw new IllegalArgumentException("La date de début est obligatoire.");
        }
        if (p.getDureeMois() <= 0) {
            throw new IllegalArgumentException("La durée doit être supérieure à 0.");
        }
        if (p.getEtat() == null) {
            throw new IllegalArgumentException("L'état d'avancement est obligatoire.");
        }
        if (p.getDateFin() != null && p.getDateFin().isBefore(p.getDateDebut())) {
            throw new IllegalArgumentException("La date de fin doit être après la date de début.");
        }
        if (p.estTermine() && p.getDateFin() == null) {
            throw new IllegalArgumentException("Un projet terminé doit avoir une date de fin.");
        }
        // NOUVEAU : contrôles sur la priorité et l'avancement
        if (!Arrays.asList(ProjetRecherche.PRIORITES).contains(p.getPriorite())) {
            throw new IllegalArgumentException("La priorité doit être Basse, Normale ou Haute.");
        }
        if (p.getAvancement() < 0 || p.getAvancement() > 100) {
            throw new IllegalArgumentException("L'avancement doit être entre 0 et 100.");
        }
        if (p instanceof ProjetTheorique) {
            String d = ((ProjetTheorique) p).getDomaineTheorique();
            if (d == null || d.trim().isEmpty()) {
                throw new IllegalArgumentException("Le domaine théorique est obligatoire.");
            }
        } else if (p instanceof ProjetExperimental) {
            String m = ((ProjetExperimental) p).getMaterielUtilise();
            if (m == null || m.trim().isEmpty()) {
                throw new IllegalArgumentException("Le matériel utilisé est obligatoire.");
            }
        }
    }

    //  règle automatique, un projet terminé est à 100 %
// 100 % <=> Terminé, avec une date de fin
private void appliquerRegles(ProjetRecherche p) throws SQLException {
        if ((p.getDateFin() != null || p.getAvancement() == 100) && !p.estTermine()) {
     for (EtatAvancement e : new EtatAvancementService().lister()) {
            if ("Terminé".equalsIgnoreCase(e.getLibelle())) {
                p.setEtat(e);
            }
        }
    }
    if (p.estTermine()) {
        p.setAvancement(100);
        if (p.getDateFin() == null) {
            p.setDateFin(java.time.LocalDate.now());
        }
    }
}
public void ajouter(ProjetRecherche p) throws SQLException {
    appliquerRegles(p);
    verifier(p);
    dao.ajouter(p);
}

public void modifier(ProjetRecherche p) throws SQLException {
    appliquerRegles(p);
    verifier(p);
    dao.modifier(p);
}

    public void supprimer(int idProjet) throws SQLException {
        dao.supprimer(idProjet);
    }

    public ProjetRecherche trouverParId(int idProjet) throws SQLException {
        return dao.trouverParId(idProjet);
    }

    public List<ProjetRecherche> lister() throws SQLException {
        return dao.lister();
    }

    public List<ProjetRecherche> rechercher(String motCle) throws SQLException {
        return dao.rechercher(motCle.trim());
    }

    public List<ProjetRecherche> filtrer(String type, Integer idEtat) throws SQLException {
        return dao.filtrer(type, idEtat);
    }

    public List<ProjetRecherche> listerEnRetard() throws SQLException {
        return dao.listerEnRetard();
    }

    public Map<String, Integer> compterParType() throws SQLException {
        return dao.compterParType();
    }
        // NOUVEAU
    public List<ProjetRecherche> filtrer(String motCle, String type, Integer idEtat) throws SQLException {
        return dao.filtrer(motCle, type, idEtat);
    }

    // NOUVEAU
    public Map<String, Integer> compterParChercheur() throws SQLException {
        return dao.compterParChercheur();
    }

    // NOUVEAU
    public Map<String, Integer> compterParEncadreur() throws SQLException {
        return dao.compterParEncadreur();
    }
}