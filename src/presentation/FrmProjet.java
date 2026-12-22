package presentation;

import dao.EtatAvancement;
import dao.ProjetExperimental;
import dao.ProjetRecherche;
import dao.ProjetTheorique;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import service.EtatAvancementService;
import service.ProjetService;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
public class FrmProjet extends JDialog {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ProjetService projetService = new ProjetService();
    private EtatAvancementService etatService = new EtatAvancementService();
    private FrmPrincipal fenetreParent;
    private ProjetRecherche projet; // null = ajout, sinon = modification

    private JComboBox<String> comboType = new JComboBox<>(new String[]{"Théorique", "Expérimental"});
    private JTextField txtTitre = new JTextField(25);
    private JTextArea txtDescription = new JTextArea(3, 25);
    private JTextField txtDateDebut = new JTextField(10);
    private JSpinner spinDuree = new JSpinner(new SpinnerNumberModel(12, 1, 600, 1));
    private JTextField txtDateFin = new JTextField(10);
    private JTextField txtEncadreur = new JTextField(25);
        private JTextField txtChercheur = new JTextField(25);   // NOUVEAU
    private JComboBox<EtatAvancement> comboEtat = new JComboBox<>();

    // NOUVEAU : priorité et avancement
    private JComboBox<String> comboPriorite = new JComboBox<>(ProjetRecherche.PRIORITES);
    private JSlider sliderAvancement = new JSlider(0, 100, 0);
    private JLabel lblAvancement = new JLabel("0 %");
        private int avancementAvant = 0;
    private EtatAvancement etatAvant;
    private boolean dateFinAppliquee = false;

    private JTextField txtDomaine = new JTextField(25);
    private JTextField txtMethode = new JTextField(25);
    private JTextField txtMateriel = new JTextField(25);
    private JTextField txtSalle = new JTextField(25);

    private CardLayout cartes = new CardLayout();
    private JPanel panneauSpecifique = new JPanel(cartes);

    private JButton btnEnregistrer = Theme.bouton("Enregistrer");
    private JButton btnAnnuler = Theme.boutonContour("Annuler");   // NOUVEAU : bouton secondaire

    public FrmProjet(FrmPrincipal fenetreParent, ProjetRecherche projet) {
        super(fenetreParent, projet == null ? "Nouveau projet" : "Modifier le projet", true);
        this.fenetreParent = fenetreParent;
        this.projet = projet;

        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.PLASTER);

        String titre = (projet == null) ? "Nouveau projet" : "Modifier le projet";
        add(Theme.bandeau(titre, "Remplis les champs puis enregistre"), BorderLayout.NORTH);
        add(construireFormulaire(), BorderLayout.CENTER);
        add(construireBoutons(), BorderLayout.SOUTH);

        chargerEtats();
        comboType.addActionListener(e -> afficherChampsSpecifiques());
        comboEtat.addActionListener(e -> verrouillerAvancementSiTermine());               // NOUVEAU
        sliderAvancement.addChangeListener(e ->                                            // NOUVEAU
                lblAvancement.setText(sliderAvancement.getValue() + " %"));
        btnEnregistrer.addActionListener(e -> enregistrer());
        btnAnnuler.addActionListener(e -> dispose());

        if (projet != null) {
            remplirFormulaire();
        }
        verrouillerAvancementSiTermine(); 
                if (projet != null && projet.estTermine()) {
            avancementAvant = 90;
        }
        txtDateFin.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { appliquerDateFin(); }
            public void removeUpdate(DocumentEvent e) { appliquerDateFin(); }
            public void changedUpdate(DocumentEvent e) { appliquerDateFin(); }
        });
        appliquerDateFin();
        afficherChampsSpecifiques();

        pack();
        setLocationRelativeTo(fenetreParent);
    }

    private void ligne(JPanel p, int y, String texte, JComponent champ) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.gridy = y;

        g.gridx = 0;
        p.add(Theme.etiquette(texte), g);

        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        champ.setFont(Theme.POLICE);
        p.add(champ, g);
    }

    private JPanel construireFormulaire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.PLASTER);
        p.setBorder(new EmptyBorder(14, 24, 6, 24));

        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        JScrollPane zoneDescription = new JScrollPane(txtDescription);
        zoneDescription.setBorder(Theme.bordureFine());

        // NOUVEAU : infobulles
        txtDateDebut.setToolTipText("Format JJ/MM/AAAA, par exemple 01/09/2026");
        txtDateFin.setToolTipText("À laisser vide tant que le projet n'est pas terminé");
        spinDuree.setToolTipText("Durée prévue du projet, en mois");
        comboPriorite.setToolTipText("Importance du projet pour le laboratoire");
        sliderAvancement.setToolTipText("Pourcentage de réalisation du projet");

        // NOUVEAU : ligne avancement = curseur + valeur affichée
        sliderAvancement.setBackground(Theme.PLASTER);
        sliderAvancement.setMajorTickSpacing(25);
        sliderAvancement.setPaintTicks(true);
        lblAvancement.setFont(Theme.POLICE_GRAS);
        lblAvancement.setForeground(Theme.SOOT);
        JPanel ligneAvancement = new JPanel(new BorderLayout(10, 0));
        ligneAvancement.setBackground(Theme.PLASTER);
        ligneAvancement.add(sliderAvancement, BorderLayout.CENTER);
        ligneAvancement.add(lblAvancement, BorderLayout.EAST);
        ligne(p, 0, "Type", comboType);
        ligne(p, 1, "Titre *", txtTitre);
        ligne(p, 2, "Description", zoneDescription);
        ligne(p, 3, "Date de début * (JJ/MM/AAAA)", txtDateDebut);
        ligne(p, 4, "Durée prévue (mois) *", spinDuree);
        ligne(p, 5, "Date de fin réelle (JJ/MM/AAAA)", txtDateFin);
        ligne(p, 6, "Chercheur *", txtChercheur);            // NOUVEAU
        ligne(p, 7, "Encadreur", txtEncadreur);               // 6 devient 7
        ligne(p, 8, "État d'avancement *", comboEtat);        // 7 devient 8
        ligne(p, 9, "Priorité", comboPriorite);               // 8 devient 9
        ligne(p, 10, "Avancement", ligneAvancement);        


        // Champs propres à chaque type, affichés selon le type choisi
        JPanel theorique = new JPanel(new GridBagLayout());
        theorique.setBackground(Theme.PLASTER);
        ligne(theorique, 0, "Domaine théorique *", txtDomaine);
        ligne(theorique, 1, "Méthode d'analyse", txtMethode);

        JPanel experimental = new JPanel(new GridBagLayout());
        experimental.setBackground(Theme.PLASTER);
        ligne(experimental, 0, "Matériel utilisé *", txtMateriel);
        ligne(experimental, 1, "Laboratoire / salle", txtSalle);

        panneauSpecifique.setBackground(Theme.PLASTER);
        panneauSpecifique.add(theorique, "Théorique");
        panneauSpecifique.add(experimental, "Expérimental");

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 11;                                    // NOUVEAU : 8 devient 10
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(panneauSpecifique, g);
        return p;
    }

    private JPanel construireBoutons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        p.setBackground(Theme.PLASTER);
        p.add(btnEnregistrer);
        p.add(btnAnnuler);
        return p;
    }

    private void chargerEtats() {
        try {
            for (EtatAvancement e : etatService.lister()) {
                comboEtat.addItem(e);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }

    private void afficherChampsSpecifiques() {
        cartes.show(panneauSpecifique, (String) comboType.getSelectedItem());
        pack();
    }

    // NOUVEAU : si l'état est « Terminé », l'avancement passe à 100 % et se bloque
    private void verrouillerAvancementSiTermine() {
        EtatAvancement e = (EtatAvancement) comboEtat.getSelectedItem();
        if (estEtatTermine(e)) {
            if (sliderAvancement.isEnabled()) {
                int valeur = sliderAvancement.getValue();
                avancementAvant = valeur < 100 ? valeur : 90;
            }
            sliderAvancement.setValue(100);
            sliderAvancement.setEnabled(false);
        } else if (!sliderAvancement.isEnabled()) {
            sliderAvancement.setValue(avancementAvant);
            sliderAvancement.setEnabled(true);
        }
    }

    private boolean estEtatTermine(EtatAvancement e) {
        return e != null && "Terminé".equalsIgnoreCase(e.getLibelle());
    }

    private void appliquerDateFin() {
        boolean valide = false;
        try {
            LocalDate fin = LocalDate.parse(txtDateFin.getText().trim(), FORMAT);
            valide = !fin.isAfter(LocalDate.now());
            valide = valide && !fin.isBefore(LocalDate.parse(txtDateDebut.getText().trim(), FORMAT));
        } catch (DateTimeParseException ex) {
            // date incomplète
        }

        if (valide) {
            if (!dateFinAppliquee) {
                etatAvant = (EtatAvancement) comboEtat.getSelectedItem();
                dateFinAppliquee = true;
            }
            for (int i = 0; i < comboEtat.getItemCount(); i++) {
                if (estEtatTermine(comboEtat.getItemAt(i))) {
                    comboEtat.setSelectedIndex(i);
                }
            }
            comboEtat.setEnabled(false);
        } else if (dateFinAppliquee) {
            dateFinAppliquee = false;
            comboEtat.setEnabled(true);
            comboEtat.setSelectedItem(estEtatTermine(etatAvant) ? etatParDefaut() : etatAvant);
        }
    }

    private EtatAvancement etatParDefaut() {
        EtatAvancement choix = null;
        for (int i = 0; i < comboEtat.getItemCount(); i++) {
            EtatAvancement e = comboEtat.getItemAt(i);
            if ("En cours".equalsIgnoreCase(e.getLibelle())) {
                return e;
            }
            if (choix == null && !estEtatTermine(e)) {
                choix = e;
            }
        }
        return choix;
    }

    private void remplirFormulaire() {
        comboType.setSelectedItem(projet.getType());
        comboType.setEnabled(false); // on ne change pas le type d'un projet existant
        txtTitre.setText(projet.getTitre());
        txtDescription.setText(projet.getDescription());
        txtDateDebut.setText(projet.getDateDebut().format(FORMAT));
        spinDuree.setValue(projet.getDureeMois());
        if (projet.getDateFin() != null) {
            txtDateFin.setText(projet.getDateFin().format(FORMAT));
        }
        txtEncadreur.setText(projet.getEncadreur());
         txtChercheur.setText(projet.getChercheur());          // NOUVEAU
        comboEtat.setSelectedItem(projet.getEtat());
        comboPriorite.setSelectedItem(projet.getPriorite());   // NOUVEAU
        sliderAvancement.setValue(projet.getAvancement());     // NOUVEAU

        if (projet instanceof ProjetTheorique) {
            ProjetTheorique t = (ProjetTheorique) projet;
            txtDomaine.setText(t.getDomaineTheorique());
            txtMethode.setText(t.getMethodeAnalyse());
        } else if (projet instanceof ProjetExperimental) {
            ProjetExperimental x = (ProjetExperimental) projet;
            txtMateriel.setText(x.getMaterielUtilise());
            txtSalle.setText(x.getLaboratoireSalle());
        }
    }

    // Lit une date saisie en JJ/MM/AAAA ; lance une exception avec un message clair si elle est invalide
    private LocalDate lireDate(String texte, String nom, boolean obligatoire) {
        texte = texte.trim();
        if (texte.isEmpty()) {
            if (obligatoire) {
                throw new IllegalArgumentException(nom + " est obligatoire.");
            }
            return null;
        }
        try {
            return LocalDate.parse(texte, FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(nom + " est invalide. Utilise le format JJ/MM/AAAA.");
        }
    }

    private void enregistrer() {
        try {
            LocalDate debut = lireDate(txtDateDebut.getText(), "La date de début", true);
            LocalDate fin = lireDate(txtDateFin.getText(), "La date de fin", false);
            int duree = (int) spinDuree.getValue();
            EtatAvancement etat = (EtatAvancement) comboEtat.getSelectedItem();
            int id = (projet == null) ? 0 : projet.getIdProjet();
            String titre = txtTitre.getText().trim();
            String description = txtDescription.getText().trim();
            String encadreur = txtEncadreur.getText().trim();

            ProjetRecherche p;
            if ("Théorique".equals(comboType.getSelectedItem())) {
                p = new ProjetTheorique(id, titre, description, debut, duree, fin, encadreur, etat,
                        txtDomaine.getText().trim(), txtMethode.getText().trim());
            } else {
                p = new ProjetExperimental(id, titre, description, debut, duree, fin, encadreur, etat,
                        txtMateriel.getText().trim(), txtSalle.getText().trim());
            }
            p.setPriorite((String) comboPriorite.getSelectedItem());   // NOUVEAU
            p.setAvancement(sliderAvancement.getValue());          
                        p.setChercheur(txtChercheur.getText().trim());    // NOUVEAU// NOUVEAU

            if (projet == null) {
                projetService.ajouter(p);
            } else {
                projetService.modifier(p);
            }
            fenetreParent.rafraichir();
            dispose();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Saisie incorrecte",
                    JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}