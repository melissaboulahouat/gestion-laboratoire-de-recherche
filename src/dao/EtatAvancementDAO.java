package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EtatAvancementDAO {

    // Retourne tous les états
    public List<EtatAvancement> lister() throws SQLException {
        List<EtatAvancement> liste = new ArrayList<>();
        String sql = "SELECT id_etat, libelle FROM etat_avancement ORDER BY id_etat";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new EtatAvancement(rs.getInt("id_etat"), rs.getString("libelle")));
            }
        }
        return liste;
    }

    // Retourne un état par son id (null s'il n'existe pas)
    public EtatAvancement trouverParId(int id) throws SQLException {
        String sql = "SELECT id_etat, libelle FROM etat_avancement WHERE id_etat = ?";
        try (Connection cn = ConnexionBD.getConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new EtatAvancement(rs.getInt("id_etat"), rs.getString("libelle"));
                }
            }
        }
        return null;
    }
}