package presentation;

import dao.ProjetRecherche;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import service.ProjetService;

public class PanelAccueil extends JPanel {

    private final ProjetService projetService = new ProjetService();
    private final JPanel liste = new JPanel();

    public PanelAccueil(Runnable surEntrer) {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.PLASTER);
        setBorder(new EmptyBorder(22, 80, 22, 80));

        JLabel bienvenue = new JLabel("Bienvenue", JLabel.CENTER);
        bienvenue.setFont(new Font("Serif", Font.BOLD, 30));
        bienvenue.setForeground(Theme.SOOT);
        JLabel sousTitre = new JLabel("Les projets du laboratoire", JLabel.CENTER);
        sousTitre.setFont(Theme.POLICE);
        sousTitre.setForeground(Theme.MOSS);
        JPanel titres = new JPanel(new GridLayout(2, 1, 0, 2));
        titres.setOpaque(false);
        titres.add(bienvenue);
        titres.add(sousTitre);
        add(titres, BorderLayout.NORTH);

        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        liste.setBackground(Theme.PLASTER);
        JScrollPane defilement = new JScrollPane(liste);
        defilement.setBorder(Theme.bordureFine());
        defilement.getViewport().setBackground(Theme.PLASTER);
        add(defilement, BorderLayout.CENTER);

        JButton btnEntrer = Theme.bouton("Entrer");
        btnEntrer.addActionListener(e -> surEntrer.run());
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        bas.setOpaque(false);
        bas.add(btnEntrer);
        add(bas, BorderLayout.SOUTH);
    }

    // Recharge la liste des titres depuis la base
    public void actualiser() {
        liste.removeAll();
        try {
            java.util.List<ProjetRecherche> projets = projetService.lister();
            if (projets.isEmpty()) {
                liste.add(ligne("Aucun projet pour le moment."));
            }
            for (ProjetRecherche p : projets) {
                liste.add(ligne(p.getTitre()));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
        liste.revalidate();
        liste.repaint();
    }

    private JPanel ligne(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(Theme.POLICE);
        l.setForeground(Theme.SOOT);
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.PLASTER);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.TRAIT),
                new EmptyBorder(11, 16, 11, 16)));
        p.add(l, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }
}