
package service;

import dao.EtatAvancement;
import dao.EtatAvancementDAO;
import java.sql.SQLException;
import java.util.List;

public class EtatAvancementService {
    private EtatAvancementDAO dao = new EtatAvancementDAO();

    public List<EtatAvancement> lister() throws SQLException {
        return dao.lister();
    }
}