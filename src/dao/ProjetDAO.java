package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.*;


public class ProjetDAO {

    private static final String SELECT_BASE =
        "SELECT p.*, e.libelle FROM projet p JOIN etat_avancement e ON p.id_etat = e.id_etat";

    // Remplit les 15 premiers paramètres (utilisé par ajouter et modifier)
    private void remplir(PreparedStatement ps, ProjetRecherche p) throws SQLException {
        ps.setString(1, p.getTitre());
        ps.setString(2, p.getDescription());
        ps.setDate(3, Date.valueOf(p.getDateDebut()));
        ps.setInt(4, p.getDureeMois());
        if (p.getDateFin() != null) {
            ps.setDate(5, Date.valueOf(p.getDateFin()));
        } else {
            ps.setNull(5, Types.DATE);
        }
        ps.setString(6, p.getEncadreur());
        ps.setString(7, p.getType());

        String domaine = null, methode = null, materiel = null, salle = null;
        if (p instanceof ProjetTheorique) {
            ProjetTheorique t = (ProjetTheorique) p;
            domaine = t.getDomaineTheorique();
            methode = t.getMethodeAnalyse();
        } else if (p instanceof ProjetExperimental) {
            ProjetExperimental x = (ProjetExperimental) p;
            materiel = x.getMaterielUtilise();
            salle = x.getLaboratoireSalle();
        }
        ps.setString(8, domaine);
        ps.setString(9, methode);
        ps.setString(10, materiel);
        ps.setString(11, salle);
        ps.setInt(12, p.getEtat().getIdEtat());
        ps.setString(13, p.getPriorite());
        ps.setInt(14, p.getAvancement());
        ps.setString(15, p.getChercheur());   
    }

    // Transforme une ligne MySQL en objet Java (théorique ou expérimental)
    private ProjetRecherche construire(ResultSet rs) throws SQLException {
        EtatAvancement etat = new EtatAvancement(rs.getInt("id_etat"), rs.getString("libelle"));
        Date df = rs.getDate("date_fin");
        java.time.LocalDate dateFin = (df != null) ? df.toLocalDate() : null;

        ProjetRecherche p;
        if (rs.getString("type").equals("Théorique")) {
            p = new ProjetTheorique(rs.getInt("id_projet"), rs.getString("titre"),
                    rs.getString("description"), rs.getDate("date_debut").toLocalDate(),
                    rs.getInt("duree_mois"), dateFin, rs.getString("encadreur"), etat,
                    rs.getString("domaine_theorique"), rs.getString("methode_analyse"));
        } else {
            p = new ProjetExperimental(rs.getInt("id_projet"), rs.getString("titre"),
                    rs.getString("description"), rs.getDate("date_debut").toLocalDate(),
                    rs.getInt("duree_mois"), dateFin, rs.getString("encadreur"), etat,
                    rs.getString("materiel_utilise"), rs.getString("laboratoire_salle"));
        }
        p.setPriorite(rs.getString("priorite"));
        p.setAvancement(rs.getInt("avancement"));
        p.setChercheur(rs.getString("chercheur"));   // NOUVEAU
        return p;
    }

    public void ajouter(ProjetRecherche p) throws SQLException {
        // NOUVEAU : chercheur ajouté à la fin, 15 « ? »
        String sql = "INSERT INTO projet (titre, description, date_debut, duree_mois, date_fin, "
                + "encadreur, type, domaine_theorique, methode_analyse, materiel_utilise, "
                + "laboratoire_salle, id_etat, priorite, avancement, chercheur) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, p);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    p.setIdProjet(cles.getInt(1));
                }
            }
        }
    }

    public void modifier(ProjetRecherche p) throws SQLException {
        // NOUVEAU : chercheur=?, et l'id passe au paramètre 16
        String sql = "UPDATE projet SET titre=?, description=?, date_debut=?, duree_mois=?, "
                + "date_fin=?, encadreur=?, type=?, domaine_theorique=?, methode_analyse=?, "
                + "materiel_utilise=?, laboratoire_salle=?, id_etat=?, priorite=?, avancement=?, "
                + "chercheur=? WHERE id_projet=?";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            remplir(ps, p);
            ps.setInt(16, p.getIdProjet());   // NOUVEAU : 16 au lieu de 15
            ps.executeUpdate();
        }
    }

    public void supprimer(int idProjet) throws SQLException {
        String sql = "DELETE FROM projet WHERE id_projet = ?";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idProjet);
            ps.executeUpdate();
        }
    }

    public ProjetRecherche trouverParId(int idProjet) throws SQLException {
        String sql = SELECT_BASE + " WHERE p.id_projet = ?";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idProjet);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construire(rs);
                }
            }
        }
        return null;
    }

    public List<ProjetRecherche> lister() throws SQLException {
        return filtrer(null, null);
    }

    // NOUVEAU : la recherche réutilise filtrer, et cherche aussi dans le chercheur
    public List<ProjetRecherche> rechercher(String motCle) throws SQLException {
        return filtrer(motCle, null, null);
    }

    // Ancienne version conservée : elle appelle la nouvelle sans mot-clé
    public List<ProjetRecherche> filtrer(String type, Integer idEtat) throws SQLException {
        return filtrer(null, type, idEtat);
    }

    // NOUVEAU : mot-clé + type + état en une seule requête (null = pas de filtre sur ce critère)
    public List<ProjetRecherche> filtrer(String motCle, String type, Integer idEtat) throws SQLException {
        List<ProjetRecherche> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT_BASE + " WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (motCle != null && !motCle.trim().isEmpty()) {
            sql.append(" AND (p.titre LIKE ? OR p.chercheur LIKE ? OR p.encadreur LIKE ?)");
            String modele = "%" + motCle.trim() + "%";
            params.add(modele);
            params.add(modele);
            params.add(modele);
        }
        if (type != null && !type.isEmpty()) {
            sql.append(" AND p.type = ?");
            params.add(type);
        }
        if (idEtat != null) {
            sql.append(" AND p.id_etat = ?");
            params.add(idEtat);
        }
        sql.append(" ORDER BY p.id_projet");

        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(construire(rs));
                }
            }
        }
        return liste;
    }

    // Projets dont la date de fin prévue est dépassée
    public List<ProjetRecherche> listerEnRetard() throws SQLException {
        List<ProjetRecherche> enRetard = new ArrayList<>();
        for (ProjetRecherche p : lister()) {
                        if (p.estEnRetard() && !p.estTermine()) {
                enRetard.add(p);
            }
        }
        return enRetard;
    }

    // Nombre de projets par type
    public Map<String, Integer> compterParType() throws SQLException {
        return compter("SELECT type AS nom, COUNT(*) AS nb FROM projet GROUP BY type");
    }

    // NOUVEAU : nombre de projets par chercheur (nom vide = « Non renseigné »)
    public Map<String, Integer> compterParChercheur() throws SQLException {
        return compter("SELECT COALESCE(NULLIF(TRIM(chercheur), ''), 'Non renseigné') AS nom, "
                + "COUNT(*) AS nb FROM projet GROUP BY nom ORDER BY nom");
    }

    // NOUVEAU : nombre de projets par encadreur
    public Map<String, Integer> compterParEncadreur() throws SQLException {
        return compter("SELECT COALESCE(NULLIF(TRIM(encadreur), ''), 'Non renseigné') AS nom, "
                + "COUNT(*) AS nb FROM projet GROUP BY nom ORDER BY nom");
    }

    // NOUVEAU : méthode commune aux trois comptages (la requête vient toujours du code, jamais de l'utilisateur)
    private Map<String, Integer> compter(String sql) throws SQLException {
        Map<String, Integer> resultat = new LinkedHashMap<>();
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultat.put(rs.getString("nom"), rs.getInt("nb"));
            }
        }
        return resultat;
    }
}